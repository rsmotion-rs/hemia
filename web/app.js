(() => {
  "use strict";

  const STORAGE_KEY = "hemia_web_pwa_v1";
  const DISCLAIMER =
    "HEMIA supports users and does not replace doctors or professional medical advice. Always consult a qualified doctor for diagnosis or treatment.";

  const ASSISTANTS = [
    {
      id: "health_info",
      title: "Health Info",
      subtitle: "Clear plain-language terms & lab basics",
      color: "#38BDF8",
      icon: "🩺",
      chips: [
        "What is blood pressure?",
        "What does HbA1c mean?",
        "LDL vs HDL cholesterol",
        "When should I see a doctor?"
      ]
    },
    {
      id: "medicine_reminder",
      title: "Medicine Helper",
      subtitle: "Before/after food & daily habit tips",
      color: "#10B981",
      icon: "💊",
      chips: [
        "Before vs after food",
        "What if I miss a dose?",
        "Tips to remember pills",
        "Storing medicines safely"
      ]
    },
    {
      id: "wellness_guide",
      title: "Wellness Guide",
      subtitle: "Walking, hydration, sleep & nutrition 40+",
      color: "#F59E0B",
      icon: "☀️",
      chips: [
        "Daily walking goal after 40",
        "How much water daily?",
        "Better sleep habits",
        "Balanced meal plate"
      ]
    },
    {
      id: "everyday_qa",
      title: "Everyday Q&A",
      subtitle: "Quick everyday wellness questions",
      color: "#818CF8",
      icon: "💬",
      chips: [
        "Gentle neck & back stretch",
        "Feeling tired often",
        "Healthy snack ideas",
        "Eye strain relief"
      ]
    }
  ];

  const todayKey = () => {
    const d = new Date();
    const m = String(d.getMonth() + 1).padStart(2, "0");
    const day = String(d.getDate()).padStart(2, "0");
    return `${d.getFullYear()}-${m}-${day}`;
  };

  const defaultState = () => ({
    name: "Friend",
    theme: window.matchMedia && window.matchMedia("(prefers-color-scheme: dark)").matches ? "dark" : "light",
    fontSize: "normal",
    autoSpeak: false,
    medicines: [],
    takenByDate: {},
    chats: {
      health_info: [],
      medicine_reminder: [],
      wellness_guide: [],
      everyday_qa: []
    }
  });

  function loadState() {
    try {
      const raw = localStorage.getItem(STORAGE_KEY);
      if (!raw) return defaultState();
      const parsed = JSON.parse(raw);
      const base = defaultState();
      return {
        ...base,
        ...parsed,
        name: typeof parsed.name === "string" ? parsed.name.slice(0, 60) : base.name,
        theme: parsed.theme === "dark" ? "dark" : "light",
        fontSize: parsed.fontSize === "large" ? "large" : "normal",
        autoSpeak: Boolean(parsed.autoSpeak),
        medicines: Array.isArray(parsed.medicines) ? parsed.medicines : [],
        takenByDate: parsed.takenByDate && typeof parsed.takenByDate === "object" ? parsed.takenByDate : {},
        chats: {
          ...base.chats,
          ...(parsed.chats && typeof parsed.chats === "object" ? parsed.chats : {})
        }
      };
    } catch {
      return defaultState();
    }
  }

  let state = loadState();
  let activeTab = "home";
  let activeAssistantId = null;
  let toastTimer = null;

  const appRoot = document.getElementById("app");
  const modalRoot = document.getElementById("modal-root");
  const toastRoot = document.getElementById("toast-root");
  const navPill = document.getElementById("nav-pill");
  const navWrap = document.querySelector(".bottom-nav-wrap");

  function saveState() {
    try {
      localStorage.setItem(STORAGE_KEY, JSON.stringify(state));
    } catch {
      showToast("Storage is full on this browser.");
    }
  }

  function applyPreferences() {
    document.documentElement.setAttribute("data-theme", state.theme);
    document.documentElement.setAttribute("data-font", state.fontSize);
  }

  function showToast(message) {
    toastRoot.textContent = message;
    toastRoot.className = "toast";
    clearTimeout(toastTimer);
    toastTimer = setTimeout(() => toastRoot.classList.add("hidden"), 2400);
  }

  function el(tag, attrs = {}, children = []) {
    const node = document.createElement(tag);
    Object.entries(attrs).forEach(([k, v]) => {
      if (v === undefined || v === null) return;
      if (k === "className") node.className = v;
      else if (k === "text") node.textContent = v;
      else if (k === "style") node.setAttribute("style", v);
      else if (k.startsWith("on") && typeof v === "function") {
        node.addEventListener(k.slice(2).toLowerCase(), v);
      } else {
        node.setAttribute(k, String(v));
      }
    });
    (Array.isArray(children) ? children : [children]).forEach((child) => {
      if (child === null || child === undefined) return;
      if (typeof child === "string") node.appendChild(document.createTextNode(child));
      else node.appendChild(child);
    });
    return node;
  }

  function formatTime(hhmm) {
    const [hRaw, mRaw] = String(hhmm || "08:00").split(":");
    let h = Math.max(0, Math.min(23, Number(hRaw) || 0));
    const m = Math.max(0, Math.min(59, Number(mRaw) || 0));
    const period = h >= 12 ? "PM" : "AM";
    const h12 = h % 12 === 0 ? 12 : h % 12;
    return `${h12}:${String(m).padStart(2, "0")} ${period}`;
  }

  function getTakenSet() {
    const arr = state.takenByDate[todayKey()];
    return new Set(Array.isArray(arr) ? arr : []);
  }

  function toggleTaken(medId) {
    const key = todayKey();
    const set = getTakenSet();
    if (set.has(medId)) set.delete(medId);
    else set.add(medId);
    state.takenByDate[key] = Array.from(set);
    saveState();
    render();
  }

  function sortedMeds() {
    return [...state.medicines].sort((a, b) => String(a.time || "08:00").localeCompare(String(b.time || "08:00")));
  }

  function getGreeting() {
    const hr = new Date().getHours();
    if (hr < 12) return "Good morning";
    if (hr < 17) return "Good afternoon";
    return "Good evening";
  }

  function speakText(text) {
    if (!("speechSynthesis" in window)) {
      showToast("Read-aloud is not supported in this browser.");
      return;
    }
    window.speechSynthesis.cancel();
    const utter = new SpeechSynthesisUtterance(String(text || "").slice(0, 1200));
    utter.rate = 0.94;
    utter.pitch = 1.0;
    window.speechSynthesis.speak(utter);
  }

  function startVoiceInput(onText) {
    const SR = window.SpeechRecognition || window.webkitSpeechRecognition;
    if (!SR) {
      showToast("Voice input works best in Chrome or Edge.");
      return;
    }
    const recognition = new SR();
    recognition.lang = navigator.language || "en-US";
    recognition.interimResults = false;
    recognition.maxAlternatives = 1;
    showToast("Listening… speak now");
    recognition.onresult = (event) => {
      const spoken = event.results?.[0]?.[0]?.transcript?.trim() || "";
      if (spoken) onText(spoken);
    };
    recognition.onerror = () => showToast("Could not hear clearly. Please try again.");
    try {
      recognition.start();
    } catch {
      showToast("Microphone is busy. Please try again.");
    }
  }

  // Safe, honest built-in educational guidance for offline web PWA usage.
  function generateReferenceReply(assistantId, query) {
    const q = query.toLowerCase();
    const rules = [
      {
        match: ["blood pressure", "bp"],
        text: "Blood pressure measures the force of blood pushing against artery walls as your heart pumps. For many adults, readings under 120/80 mmHg are considered normal, while consistently elevated readings (130/80 or higher) should be discussed with your doctor. Rest quietly for 5 minutes before measuring at home."
      },
      {
        match: ["hba1c", "a1c", "sugar", "diabetes"],
        text: "HbA1c reflects your average blood sugar level over the past 2–3 months. Many labs list below 5.7% as normal, 5.7%–6.4% as prediabetes, and 6.5% or higher as diabetes — your doctor will interpret your target based on your age and overall health."
      },
      {
        match: ["cholesterol", "ldl", "hdl"],
        text: "LDL is often called 'bad' cholesterol because excess amounts can build up in arteries. HDL is 'good' cholesterol that helps carry extra cholesterol away. Regular walking, fiber-rich foods, and limiting fried foods support healthier numbers — review your lab chart with your doctor."
      },
      {
        match: ["before", "after food", "meal", "empty stomach"],
        text: "Some medicines absorb best on an empty stomach (typically 30–60 minutes before eating), while others are taken with or right after food to protect your stomach lining. Always check your prescription label or ask your pharmacist which applies to each medicine."
      },
      {
        match: ["miss", "forgot", "skip"],
        text: "If you miss a dose, do NOT double up unless your doctor or pharmacist specifically tells you to. General advice varies by medicine — check your leaflet or call your pharmacist for safe timing guidance."
      },
      {
        match: ["remember", "habit", "store", "storing"],
        text: "Pair medicines with a daily anchor like brushing teeth or breakfast, and keep them in a cool, dry cabinet away from bathroom steam and direct sunlight. Use HEMIA's Medicines tab to check off each dose as you take it."
      },
      {
        match: ["walk", "exercise", "step"],
        text: "After 40, even a brisk 20–30 minute daily walk supports heart health, joint comfort, mood, and steady blood sugar. Start comfortable, wear supportive shoes, and break it into two shorter 10–15 minute walks if easier."
      },
      {
        match: ["water", "hydrat"],
        text: "Many adults feel best drinking water steadily throughout the day (around 6–8 glasses, adjusting for hot weather, activity, and doctor guidance). Keep a glass beside your chair or take a few sips with every medicine check-in."
      },
      {
        match: ["sleep", "insomnia", "rest"],
        text: "For deeper sleep after 40: keep a steady bedtime, dim bright screens 45 minutes before bed, limit late afternoon caffeine, and keep the room cool and quiet. Mention persistent snoring or daytime fatigue to your doctor."
      },
      {
        match: ["meal", "diet", "nutrition", "snack", "food"],
        text: "A simple balanced plate: half colorful vegetables or fruits, one quarter lean protein (dal, eggs, fish, beans, tofu), and one quarter whole grains. Smart snacks include a handful of unsalted nuts, yogurt, or sliced apple."
      },
      {
        match: ["stretch", "neck", "back", "eye", "tired", "fatigue"],
        text: "For desk or phone fatigue, try the 20-20-20 eye rule (every 20 minutes, look 20 feet away for 20 seconds) and gentle shoulder rolls. If tiredness lasts more than two weeks, ask your doctor about checking iron, vitamin B12, thyroid, or sleep quality."
      },
      {
        match: ["doctor", "emergency", "chest", "dizzy", "severe"],
        text: "Seek prompt medical care for warning signs like chest pain, shortness of breath, sudden weakness or numbness, fainting, severe headache, or sudden confusion. For ongoing questions, jot down symptoms and review them with a qualified doctor."
      }
    ];

    const found = rules.find((r) => r.match.some((k) => q.includes(k)));
    if (found) {
      return `${found.text}\n\nNote: This browser edition uses built-in quick-reference guides (no sign-in needed). For full live AI conversations, use the HEMIA Android app.`;
    }

    const fallbacks = {
      health_info:
        "I saved your question locally. In this free offline browser edition, try asking about blood pressure, HbA1c, cholesterol, or when to see a doctor — or open the HEMIA Android app for full live AI explanations.",
      medicine_reminder:
        "You can add, edit, and check off all daily medicines right in the Medicines tab (saved safely in your browser). Ask about 'before vs after food', 'missed dose', or 'storing medicines' for quick tips.",
      wellness_guide:
        "Small daily habits make a big difference after 40! Try asking about walking, water intake, sleep routines, or balanced meals for practical guidance.",
      everyday_qa:
        "Thanks for asking! In this standalone browser edition, try a starter chip below or ask about sleep, hydration, stretching, eye strain, or healthy snacks."
    };
    return fallbacks[assistantId] || fallbacks.everyday_qa;
  }

  function makeDisclaimer(compact = false) {
    return el("div", { className: "disclaimer" }, [
      el("span", { "aria-hidden": "true", text: "🛡️" }),
      el("span", {
        text: compact
          ? "Supports users — does not replace doctors or medical advice."
          : DISCLAIMER
      })
    ]);
  }

  function makeProgressRing(percent, taken, total) {
    const r = 45;
    const c = 2 * Math.PI * r;
    const offset = c * (1 - Math.max(0, Math.min(100, percent)) / 100);
    const ns = "http://www.w3.org/2000/svg";
    const svg = document.createElementNS(ns, "svg");
    svg.setAttribute("width", "112");
    svg.setAttribute("height", "112");
    svg.setAttribute("viewBox", "0 0 112 112");

    const track = document.createElementNS(ns, "circle");
    track.setAttribute("class", "ring-track");
    track.setAttribute("cx", "56");
    track.setAttribute("cy", "56");
    track.setAttribute("r", String(r));

    const prog = document.createElementNS(ns, "circle");
    prog.setAttribute("class", "ring-progress");
    prog.setAttribute("cx", "56");
    prog.setAttribute("cy", "56");
    prog.setAttribute("r", String(r));
    prog.setAttribute("stroke-dasharray", String(c));
    prog.setAttribute("stroke-dashoffset", String(offset));

    svg.appendChild(track);
    svg.appendChild(prog);

    return el("div", { className: "ring-wrap", "aria-label": `${percent} percent complete` }, [
      svg,
      el("div", { className: "ring-label" }, [
        el("div", { className: "ring-pct", text: `${percent}%` }),
        el("div", { className: "subtle", text: total > 0 ? `${taken}/${total}` : "0 meds" })
      ])
    ]);
  }

  function renderHome() {
    const meds = sortedMeds();
    const taken = getTakenSet();
    const takenCount = meds.filter((m) => taken.has(m.id)).length;
    const pct = meds.length > 0 ? Math.round((takenCount / meds.length) * 100) : 0;
    const nextMed = meds.find((m) => !taken.has(m.id)) || meds[0] || null;

    const grid = el("div", { className: "assistant-grid stagger stagger-3" });
    ASSISTANTS.forEach((a) => {
      const tile = el(
        "button",
        {
          type: "button",
          className: "glass-card interactive accent-glow assistant-tile",
          style: `--card-accent: ${a.color}; text-align: left;`,
          onClick: () => openAssistant(a.id)
        },
        [
          el("div", { className: "ai-orb", style: `--orb-color: ${a.color}; width:44px; height:44px; min-width:44px; font-size:1.2rem;`, text: a.icon }),
          el("div", { className: "stack-sm", style: "gap:3px;" }, [
            el("h3", { text: a.title }),
            el("p", { className: "subtle", text: a.subtitle })
          ])
        ]
      );
      grid.appendChild(tile);
    });

    const nextCard = nextMed
      ? el("div", { className: "glass-card accent-glow stagger stagger-2", style: "--card-accent:#10B981;" }, [
          el("div", { className: "row-between" }, [
            el("div", { className: "grow" }, [
              el("p", { className: "subtle", text: taken.has(nextMed.id) ? "All caught up for today" : "Next reminder" }),
              el("h2", { text: nextMed.name }),
              el("p", {
                className: "muted",
                text: `${nextMed.dosage} · ${formatTime(nextMed.time)} · ${nextMed.meal}`
              })
            ]),
            el("button", {
              type: "button",
              className: `check-circle ${taken.has(nextMed.id) ? "taken" : ""}`,
              "aria-label": taken.has(nextMed.id) ? `Mark ${nextMed.name} pending` : `Mark ${nextMed.name} taken`,
              text: "✓",
              onClick: () => toggleTaken(nextMed.id)
            })
          ])
        ])
      : el("div", { className: "glass-card interactive accent-glow stagger stagger-2", style: "--card-accent:#10B981;", onClick: () => openMedModal(null) }, [
          el("div", { className: "row-between" }, [
            el("div", { className: "grow" }, [
              el("h3", { text: "Add your first medicine" }),
              el("p", { className: "subtle", text: "Track daily doses and meal instructions privately in your browser." })
            ]),
            el("span", { className: "icon-btn", "aria-hidden": "true", text: "+" })
          ])
        ]);

    return el("div", { className: "stack" }, [
      el("div", { className: "row-between stagger" }, [
        el("div", {}, [
          el("p", { className: "subtle", text: `${getGreeting()},` }),
          el("h1", { text: state.name || "Friend" })
        ]),
        el("button", {
          type: "button",
          className: "icon-btn",
          "aria-label": "Toggle light or dark glass theme",
          text: state.theme === "dark" ? "☀️" : "🌙",
          onClick: () => {
            state.theme = state.theme === "dark" ? "light" : "dark";
            saveState();
            applyPreferences();
            render();
          }
        })
      ]),
      el("div", { className: "glass-card accent-glow stagger stagger-1", style: "--card-accent:#10B981;" }, [
        el("div", { className: "row" }, [
          makeProgressRing(pct, takenCount, meds.length),
          el("div", { className: "stack-sm grow" }, [
            el("h2", { text: "Today's Progress" }),
            el("p", {
              className: "muted",
              text:
                meds.length === 0
                  ? "No medicines scheduled yet. Tap below to add your routine."
                  : takenCount === meds.length
                    ? "Wonderful job — every dose is checked off today!"
                    : `${meds.length - takenCount} dose(s) remaining today.`
            }),
            el("button", {
              type: "button",
              className: "pill-btn secondary",
              style: "min-height:42px; width:fit-content; padding:0 16px;",
              text: "Open Schedule",
              onClick: () => switchTab("schedule")
            })
          ])
        ])
      ]),
      nextCard,
      el("p", { className: "section-title stagger stagger-3", text: "Your 4 Assistants" }),
      grid,
      el("div", { className: "stagger stagger-4" }, makeDisclaimer(true))
    ]);
  }

  function renderSchedule() {
    const meds = sortedMeds();
    const taken = getTakenSet();

    const list = el("div", { className: "stack" });
    if (meds.length === 0) {
      list.appendChild(
        el("div", { className: "glass-card stagger", style: "text-align:center; padding:28px 20px;" }, [
          el("div", { style: "font-size:2.4rem;", "aria-hidden": "true", text: "💊" }),
          el("h2", { text: "No medicines yet", style: "margin-top:8px;" }),
          el("p", { className: "muted", text: "Add your daily medicines with dose time and food instructions. Saved locally on this device.", style: "margin-top:6px;" }),
          el("button", {
            type: "button",
            className: "pill-btn",
            style: "margin-top:16px;",
            text: "+ Add Medicine",
            onClick: () => openMedModal(null)
          })
        ])
      );
    } else {
      meds.forEach((m, idx) => {
        const isTaken = taken.has(m.id);
        list.appendChild(
          el("div", { className: `glass-card accent-glow stagger stagger-${Math.min(4, idx + 1)}`, style: "--card-accent:#10B981;" }, [
            el("div", { className: "med-item" }, [
              el("button", {
                type: "button",
                className: `check-circle ${isTaken ? "taken" : ""}`,
                "aria-label": isTaken ? `Mark ${m.name} pending` : `Mark ${m.name} taken`,
                text: "✓",
                onClick: () => toggleTaken(m.id)
              }),
              el("div", { className: "grow", style: "cursor:pointer;", onClick: () => openMedModal(m) }, [
                el("h3", { className: `med-name ${isTaken ? "taken" : ""}`, text: m.name }),
                el("div", { className: "med-meta", text: `${m.dosage} · ${formatTime(m.time)} · ${m.meal}` }),
                m.notes ? el("p", { className: "subtle", text: m.notes, style: "margin-top:2px;" }) : null
              ]),
              el("button", {
                type: "button",
                className: "icon-btn",
                "aria-label": `Edit ${m.name}`,
                text: "✎",
                onClick: () => openMedModal(m)
              })
            ])
          ])
        );
      });
    }

    return el("div", { className: "stack" }, [
      el("div", { className: "row-between" }, [
        el("div", {}, [
          el("h1", { text: "Medicines" }),
          el("p", { className: "subtle", text: "Tap circle to check off today's dose" })
        ]),
        el("button", {
          type: "button",
          className: "pill-btn",
          text: "+ Add",
          onClick: () => openMedModal(null)
        })
      ]),
      list
    ]);
  }

  function renderAssistantsHub() {
    const cards = ASSISTANTS.map((a, idx) => {
      const count = (state.chats[a.id] || []).length;
      return el(
        "button",
        {
          type: "button",
          className: `glass-card interactive accent-glow stagger stagger-${idx + 1}`,
          style: `--card-accent:${a.color}; width:100%; text-align:left;`,
          onClick: () => openAssistant(a.id)
        },
        [
          el("div", { className: "row" }, [
            el("div", { className: "ai-orb", style: `--orb-color:${a.color};`, text: a.icon }),
            el("div", { className: "grow" }, [
              el("h2", { text: a.title }),
              el("p", { className: "muted", text: a.subtitle }),
              count > 0 ? el("p", { className: "subtle", text: `${count} saved message(s)` }) : null
            ]),
            el("span", { "aria-hidden": "true", style: "font-size:1.3rem; color:var(--ink-3);", text: "›" })
          ])
        ]
      );
    });

    return el("div", { className: "stack" }, [
      el("div", {}, [
        el("h1", { text: "AI Guides" }),
        el("p", { className: "muted", text: "Talk or type with any assistant. Works without sign-in." })
      ]),
      makeDisclaimer(true),
      ...cards
    ]);
  }

  function renderChat(assistantId) {
    const a = ASSISTANTS.find((item) => item.id === assistantId) || ASSISTANTS[0];
    const history = state.chats[a.id] || [];

    const messagesBox = el("div", { className: "chat-messages" });
    if (history.length === 0) {
      messagesBox.appendChild(
        el("div", { className: "glass-card accent-glow", style: `--card-accent:${a.color}; text-align:center;` }, [
          el("div", { className: "ai-orb", style: `--orb-color:${a.color}; margin:0 auto 10px;`, text: a.icon }),
          el("h2", { text: `Ask ${a.title}` }),
          el("p", { className: "muted", text: "Tap a starter question below, type a message, or use the mic button.", style: "margin-top:6px;" })
        ])
      );
    } else {
      history.forEach((msg) => {
        const bubble = el("div", { className: `bubble ${msg.role}`, style: `--chat-accent:${a.color};` }, [
          el("div", { text: msg.text }),
          msg.role === "model"
            ? el("button", {
                type: "button",
                className: "speak-btn",
                text: "🔊 Listen",
                onClick: () => speakText(msg.text)
              })
            : null
        ]);
        messagesBox.appendChild(bubble);
      });
    }

    const chips = el("div", { className: "chips-row", style: `--chat-accent:${a.color};` });
    a.chips.forEach((label) => {
      chips.appendChild(
        el("button", {
          type: "button",
          className: "chip",
          text: label,
          onClick: () => sendChat(a.id, label)
        })
      );
    });

    const input = el("input", {
      type: "text",
      placeholder: `Ask ${a.title}...`,
      maxlength: "500",
      "aria-label": `Ask ${a.title}`
    });
    input.addEventListener("keydown", (e) => {
      if (e.key === "Enter" && input.value.trim()) {
        const txt = input.value.trim();
        input.value = "";
        sendChat(a.id, txt);
      }
    });

    return el("div", { className: "stack", style: `--active-accent:${a.color}; --chat-accent:${a.color};` }, [
      el("div", { className: "row" }, [
        el("button", {
          type: "button",
          className: "icon-btn",
          "aria-label": "Back",
          text: "←",
          onClick: () => {
            activeAssistantId = null;
            window.speechSynthesis?.cancel();
            render();
          }
        }),
        el("div", { className: "ai-orb", style: `--orb-color:${a.color}; width:42px; height:42px; min-width:42px;`, text: a.icon }),
        el("div", { className: "grow" }, [
          el("h2", { text: a.title }),
          el("p", { className: "subtle", text: "Offline reference guide" })
        ]),
        history.length > 0
          ? el("button", {
              type: "button",
              className: "icon-btn",
              "aria-label": "Clear chat",
              text: "🗑",
              onClick: () => {
                state.chats[a.id] = [];
                saveState();
                render();
                showToast("Chat cleared");
              }
            })
          : null
      ]),
      makeDisclaimer(true),
      messagesBox,
      chips,
      el("div", { className: "chat-input-bar" }, [
        el("button", {
          type: "button",
          className: "icon-btn",
          style: "background:transparent; border:none;",
          "aria-label": "Speak your question",
          text: "🎤",
          onClick: () => startVoiceInput((spoken) => sendChat(a.id, spoken))
        }),
        input,
        el("button", {
          type: "button",
          className: "icon-btn",
          style: `background:${a.color}; color:#fff; border:none;`,
          "aria-label": "Send message",
          text: "➤",
          onClick: () => {
            if (!input.value.trim()) return;
            const txt = input.value.trim();
            input.value = "";
            sendChat(a.id, txt);
          }
        })
      ])
    ]);
  }

  function sendChat(assistantId, rawText) {
    const clean = String(rawText || "").trim().slice(0, 500);
    if (!clean) return;
    if (!Array.isArray(state.chats[assistantId])) state.chats[assistantId] = [];
    state.chats[assistantId].push({ role: "user", text: clean });
    const reply = generateReferenceReply(assistantId, clean);
    state.chats[assistantId].push({ role: "model", text: reply });
    saveState();
    render();
    window.scrollTo({ top: document.body.scrollHeight, behavior: "smooth" });
    if (state.autoSpeak) speakText(reply);
  }

  function openAssistant(id) {
    activeAssistantId = id;
    activeTab = "assistants";
    render();
    window.scrollTo({ top: 0 });
  }

  function renderSettings() {
    const nameInput = el("input", {
      type: "text",
      value: state.name,
      maxlength: "60",
      "aria-label": "Preferred greeting name"
    });

    return el("div", { className: "stack" }, [
      el("div", {}, [
        el("h1", { text: "Settings" }),
        el("p", { className: "muted", text: "Customize theme, readability, and local storage." })
      ]),
      el("div", { className: "glass-card stack-sm" }, [
        el("h3", { text: "Your Name" }),
        el("div", { className: "row" }, [
          el("div", { className: "field grow" }, nameInput),
          el("button", {
            type: "button",
            className: "pill-btn",
            text: "Save",
            onClick: () => {
              state.name = (nameInput.value.trim() || "Friend").slice(0, 60);
              saveState();
              showToast("Name updated");
              render();
            }
          })
        ])
      ]),
      el("div", { className: "glass-card stack-sm" }, [
        el("h3", { text: "Liquid Glass Theme" }),
        el("div", { className: "segmented" }, [
          el("button", {
            type: "button",
            className: `seg-btn ${state.theme === "light" ? "active" : ""}`,
            text: "☀️ Pearl Light",
            onClick: () => {
              state.theme = "light";
              saveState();
              applyPreferences();
              render();
            }
          }),
          el("button", {
            type: "button",
            className: `seg-btn ${state.theme === "dark" ? "active" : ""}`,
            text: "🌙 Midnight Dark",
            onClick: () => {
              state.theme = "dark";
              saveState();
              applyPreferences();
              render();
            }
          })
        ])
      ]),
      el("div", { className: "glass-card stack-sm" }, [
        el("h3", { text: "Text Size (40+ Readability)" }),
        el("div", { className: "segmented" }, [
          el("button", {
            type: "button",
            className: `seg-btn ${state.fontSize === "normal" ? "active" : ""}`,
            text: "Normal",
            onClick: () => {
              state.fontSize = "normal";
              saveState();
              applyPreferences();
              render();
            }
          }),
          el("button", {
            type: "button",
            className: `seg-btn ${state.fontSize === "large" ? "active" : ""}`,
            text: "Large",
            onClick: () => {
              state.fontSize = "large";
              saveState();
              applyPreferences();
              render();
            }
          })
        ])
      ]),
      el("div", { className: "glass-card row-between" }, [
        el("div", { className: "grow" }, [
          el("h3", { text: "Read Replies Aloud" }),
          el("p", { className: "subtle", text: "Automatically speak assistant answers using browser speech." })
        ]),
        el("button", {
          type: "button",
          className: `seg-btn ${state.autoSpeak ? "active" : ""}`,
          style: "min-width:76px;",
          text: state.autoSpeak ? "On" : "Off",
          onClick: () => {
            state.autoSpeak = !state.autoSpeak;
            saveState();
            render();
          }
        })
      ]),
      makeDisclaimer(false),
      el("button", {
        type: "button",
        className: "pill-btn danger full",
        text: "Reset Local Browser Data",
        onClick: () => {
          localStorage.removeItem(STORAGE_KEY);
          state = defaultState();
          applyPreferences();
          showToast("Local data cleared");
          render();
        }
      })
    ]);
  }

  function openMedModal(existing) {
    const isEdit = Boolean(existing);
    const nameEl = el("input", { type: "text", maxlength: "80", placeholder: "e.g., Vitamin D3", value: existing?.name || "" });
    const dosageEl = el("input", { type: "text", maxlength: "40", placeholder: "e.g., 1 tablet / 500mg", value: existing?.dosage || "" });
    const timeEl = el("input", { type: "time", value: existing?.time || "08:00" });
    const mealEl = el("select", {}, [
      el("option", { value: "After food", text: "After food", selected: (existing?.meal || "After food") === "After food" ? "selected" : null }),
      el("option", { value: "Before food", text: "Before food", selected: existing?.meal === "Before food" ? "selected" : null }),
      el("option", { value: "With food", text: "With food", selected: existing?.meal === "With food" ? "selected" : null }),
      el("option", { value: "Any time", text: "Any time", selected: existing?.meal === "Any time" ? "selected" : null })
    ]);
    const notesEl = el("textarea", { maxlength: "240", placeholder: "Optional notes...", }, existing?.notes || "");

    const closeModal = () => {
      modalRoot.textContent = "";
      modalRoot.classList.add("hidden");
    };

    const sheet = el("div", { className: "glass-card modal-sheet stack" }, [
      el("div", { className: "row-between" }, [
        el("h2", { text: isEdit ? "Edit Medicine" : "Add Medicine" }),
        el("button", { type: "button", className: "icon-btn", "aria-label": "Close", text: "✕", onClick: closeModal })
      ]),
      el("div", { className: "field" }, [el("label", { text: "Medicine name" }), nameEl]),
      el("div", { className: "field" }, [el("label", { text: "Dosage" }), dosageEl]),
      el("div", { className: "segmented" }, [
        el("div", { className: "field" }, [el("label", { text: "Dose time" }), timeEl]),
        el("div", { className: "field" }, [el("label", { text: "Meal instruction" }), mealEl])
      ]),
      el("div", { className: "field" }, [el("label", { text: "Notes (optional)" }), notesEl]),
      el("div", { className: "row" }, [
        isEdit
          ? el("button", {
              type: "button",
              className: "pill-btn danger",
              text: "Delete",
              onClick: () => {
                state.medicines = state.medicines.filter((m) => m.id !== existing.id);
                saveState();
                closeModal();
                showToast("Medicine removed");
                render();
              }
            })
          : null,
        el("button", {
          type: "button",
          className: "pill-btn grow",
          text: isEdit ? "Save Changes" : "Save Medicine",
          onClick: () => {
            const name = nameEl.value.trim().slice(0, 80);
            const dosage = dosageEl.value.trim().slice(0, 40);
            if (!name || !dosage) {
              showToast("Enter both medicine name and dosage.");
              return;
            }
            const record = {
              id: existing?.id || `med_${Date.now()}_${Math.random().toString(36).slice(2, 7)}`,
              name,
              dosage,
              time: /^\d{2}:\d{2}$/.test(timeEl.value) ? timeEl.value : "08:00",
              meal: mealEl.value || "After food",
              notes: notesEl.value.trim().slice(0, 240)
            };
            if (isEdit) {
              state.medicines = state.medicines.map((m) => (m.id === record.id ? record : m));
            } else {
              state.medicines.push(record);
            }
            saveState();
            closeModal();
            showToast(isEdit ? "Medicine updated" : "Medicine added");
            render();
          }
        })
      ])
    ]);

    modalRoot.textContent = "";
    modalRoot.className = "modal-backdrop";
    modalRoot.appendChild(sheet);
    modalRoot.onclick = (e) => {
      if (e.target === modalRoot) closeModal();
    };
  }

  function switchTab(tab) {
    activeTab = tab;
    activeAssistantId = null;
    window.speechSynthesis?.cancel();
    render();
    window.scrollTo({ top: 0 });
  }

  function updateNav() {
    const order = ["home", "schedule", "assistants", "settings"];
    const idx = Math.max(0, order.indexOf(activeTab));
    navPill.style.transform = `translate3d(${idx * 100}%, 0, 0)`;
    document.querySelectorAll(".nav-btn").forEach((btn) => {
      btn.classList.toggle("active", btn.getAttribute("data-tab") === activeTab);
    });
    navWrap.classList.toggle("hidden", Boolean(activeAssistantId));
  }

  function render() {
    applyPreferences();
    updateNav();
    appRoot.textContent = "";
    if (activeAssistantId) {
      appRoot.appendChild(renderChat(activeAssistantId));
    } else if (activeTab === "schedule") {
      appRoot.appendChild(renderSchedule());
    } else if (activeTab === "assistants") {
      appRoot.appendChild(renderAssistantsHub());
    } else if (activeTab === "settings") {
      appRoot.appendChild(renderSettings());
    } else {
      appRoot.appendChild(renderHome());
    }
  }

  document.querySelectorAll(".nav-btn").forEach((btn) => {
    btn.addEventListener("click", () => switchTab(btn.getAttribute("data-tab")));
  });

  if ("serviceWorker" in navigator) {
    window.addEventListener("load", () => {
      navigator.serviceWorker.register("./sw.js").catch(() => {});
    });
  }

  render();
})();
