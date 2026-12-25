(() => {
  "use strict";

  const STORAGE_KEY = "hemia_web_pwa_v2";
  const DISCLAIMER =
    "HEMIA supports users and does not replace doctors or professional medical advice. Always consult a qualified doctor for diagnosis or treatment.";

  const SVG_NS = "http://www.w3.org/2000/svg";
  const ICONS = {
    stethoscope: [
      ["path", { d: "M4.8 2.3A.3.3 0 1 0 5 2H4a2 2 0 0 0-2 2v5a6 6 0 0 0 6 6v0a6 6 0 0 0 6-6V4a2 2 0 0 0-2-2h-1a.2.2 0 1 0 .3.3" }],
      ["path", { d: "M8 15v1a6 6 0 0 0 6 6v0a6 6 0 0 0 6-6v-4" }],
      ["circle", { cx: "20", cy: "10", r: "2" }]
    ],
    pill: [
      ["path", { d: "m10.5 20.5 10-10a4.95 4.95 0 1 0-7-7l-10 10a4.95 4.95 0 1 0 7 7Z" }],
      ["path", { d: "m8.5 8.5 7 7" }]
    ],
    sun: [
      ["circle", { cx: "12", cy: "12", r: "4" }],
      ["path", { d: "M12 2v2M12 20v2M4.93 4.93l1.41 1.41M17.66 17.66l1.41 1.41M2 12h2M20 12h2M6.34 17.66l-1.41 1.41M19.07 4.93l-1.41 1.41" }]
    ],
    moon: [
      ["path", { d: "M12 3a6 6 0 0 0 9 9 9 9 0 1 1-9-9Z" }]
    ],
    chat: [
      ["path", { d: "M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z" }]
    ],
    shield: [
      ["path", { d: "M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z" }],
      ["path", { d: "m9 12 2 2 4-4" }]
    ],
    check: [
      ["path", { d: "M20 6 9 17l-5-5" }]
    ],
    edit: [
      ["path", { d: "M17 3a2.85 2.83 0 1 1 4 4L7.5 20.5 2 22l1.5-5.5Z" }]
    ],
    plus: [
      ["path", { d: "M12 5v14M5 12h14" }]
    ],
    back: [
      ["path", { d: "m12 19-7-7 7-7M19 12H5" }]
    ],
    chevronRight: [
      ["path", { d: "m9 18 6-6-6-6" }]
    ],
    mic: [
      ["path", { d: "M12 2a3 3 0 0 0-3 3v7a3 3 0 0 0 6 0V5a3 3 0 0 0-3-3Z" }],
      ["path", { d: "M19 10v2a7 7 0 0 1-14 0v-2" }],
      ["path", { d: "M12 19v3" }]
    ],
    send: [
      ["path", { d: "m22 2-7 20-4-9-9-4Z" }],
      ["path", { d: "M22 2 11 13" }]
    ],
    speaker: [
      ["polygon", { points: "11 5 6 9 2 9 2 15 6 15 11 19 11 5" }],
      ["path", { d: "M15.54 8.46a5 5 0 0 1 0 7.07" }],
      ["path", { d: "M19.07 4.93a10 10 0 0 1 0 14.14" }]
    ],
    stop: [
      ["rect", { x: "6", y: "6", width: "12", height: "12", rx: "2" }]
    ],
    trash: [
      ["path", { d: "M3 6h18" }],
      ["path", { d: "M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6" }],
      ["path", { d: "M8 6V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2" }]
    ],
    close: [
      ["path", { d: "M18 6 6 18M6 6l12 12" }]
    ],
    sparkles: [
      ["path", { d: "m12 3 1.9 5.1L19 10l-5.1 1.9L12 17l-1.9-5.1L5 10l5.1-1.9Z" }]
    ],
    bell: [
      ["path", { d: "M6 8a6 6 0 0 1 12 0c0 7 3 9 3 9H3s3-2 3-9" }],
      ["path", { d: "M10.3 21a1.94 1.94 0 0 0 3.4 0" }]
    ],
    arrowRight: [
      ["path", { d: "M5 12h14m-7-7 7 7-7 7" }]
    ]
  };

  function iconSvg(name, sizeClass = "ic", color = null) {
    const svg = document.createElementNS(SVG_NS, "svg");
    svg.setAttribute("class", sizeClass);
    svg.setAttribute("viewBox", "0 0 24 24");
    svg.setAttribute("fill", "none");
    svg.setAttribute("stroke", color || "currentColor");
    svg.setAttribute("stroke-width", "2");
    svg.setAttribute("stroke-linecap", "round");
    svg.setAttribute("stroke-linejoin", "round");
    svg.setAttribute("aria-hidden", "true");
    (ICONS[name] || ICONS.sparkles).forEach(([tag, attrs]) => {
      const node = document.createElementNS(SVG_NS, tag);
      Object.entries(attrs).forEach(([k, v]) => node.setAttribute(k, v));
      svg.appendChild(node);
    });
    return svg;
  }

  const ASSISTANTS = [
    {
      id: "health_info",
      title: "Health Info",
      subtitle: "Clear medical terms & lab basics",
      color: "#38BDF8",
      icon: "stethoscope",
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
      subtitle: "Before/after food & habit tips",
      color: "#10B981",
      icon: "pill",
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
      subtitle: "Walking, water, sleep & nutrition 40+",
      color: "#F59E0B",
      icon: "sun",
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
      subtitle: "Quick everyday wellness answers",
      color: "#818CF8",
      icon: "chat",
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
    return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, "0")}-${String(d.getDate()).padStart(2, "0")}`;
  };

  const defaultState = () => ({
    onboardingCompleted: false,
    name: "",
    themeMode: "system", // system | light | dark
    fontSize: "normal",  // normal | large
    reducedMotion: false,
    autoSpeak: false,
    aiMode: "offline",   // offline | online
    aiProxyUrl: "",
    geminiApiKey: "",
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
      const raw = localStorage.getItem(STORAGE_KEY) || localStorage.getItem("hemia_web_pwa_v1");
      if (!raw) return defaultState();
      const parsed = JSON.parse(raw);
      const base = defaultState();
      const legacyTheme = parsed.theme === "dark" || parsed.theme === "light" ? parsed.theme : "system";
      return {
        ...base,
        ...parsed,
        onboardingCompleted: Boolean(parsed.onboardingCompleted || (parsed.name && parsed.name !== "Friend")),
        name: typeof parsed.name === "string" ? parsed.name.slice(0, 60) : "",
        themeMode: ["system", "light", "dark"].includes(parsed.themeMode) ? parsed.themeMode : legacyTheme,
        fontSize: parsed.fontSize === "large" ? "large" : "normal",
        reducedMotion: Boolean(parsed.reducedMotion),
        autoSpeak: Boolean(parsed.autoSpeak),
        aiMode: parsed.aiMode === "online" ? "online" : "offline",
        aiProxyUrl: typeof parsed.aiProxyUrl === "string" ? parsed.aiProxyUrl.trim().slice(0, 300) : "",
        geminiApiKey: typeof parsed.geminiApiKey === "string" ? parsed.geminiApiKey.trim().slice(0, 160) : "",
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
  let isAiThinking = false;
  let isListening = false;
  let activeRecognition = null;
  let speakingIndex = null;
  let toastTimer = null;

  const appRoot = document.getElementById("app");
  const modalRoot = document.getElementById("modal-root");
  const toastRoot = document.getElementById("toast-root");
  const navPill = document.getElementById("nav-pill");
  const navWrap = document.querySelector(".bottom-nav-wrap");

  function resolvedTheme() {
    if (state.themeMode === "dark" || state.themeMode === "light") return state.themeMode;
    return window.matchMedia && window.matchMedia("(prefers-color-scheme: dark)").matches ? "dark" : "light";
  }

  function saveState() {
    try {
      localStorage.setItem(STORAGE_KEY, JSON.stringify(state));
    } catch {
      showToast("Storage is full on this browser.");
    }
  }

  function applyPreferences() {
    document.documentElement.setAttribute("data-theme", resolvedTheme());
    document.documentElement.setAttribute("data-font", state.fontSize);
    document.documentElement.setAttribute("data-motion", state.reducedMotion ? "reduced" : "full");
  }

  function showToast(message) {
    toastRoot.textContent = message;
    toastRoot.className = "toast";
    clearTimeout(toastTimer);
    toastTimer = setTimeout(() => toastRoot.classList.add("hidden"), 2500);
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
    const h = Math.max(0, Math.min(23, Number(hRaw) || 0));
    const m = Math.max(0, Math.min(59, Number(mRaw) || 0));
    return `${h % 12 === 0 ? 12 : h % 12}:${String(m).padStart(2, "0")} ${h >= 12 ? "PM" : "AM"}`;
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

  function stopSpeaking() {
    if ("speechSynthesis" in window) window.speechSynthesis.cancel();
    if (speakingIndex !== null) {
      speakingIndex = null;
      render();
    }
  }

  function toggleSpeak(idx, text) {
    if (!("speechSynthesis" in window)) {
      showToast("Read-aloud is not supported in this browser.");
      return;
    }
    if (speakingIndex === idx) {
      stopSpeaking();
      return;
    }
    window.speechSynthesis.cancel();
    const utter = new SpeechSynthesisUtterance(String(text || "").slice(0, 1400));
    utter.rate = 0.94;
    utter.pitch = 1.0;
    utter.onend = () => { speakingIndex = null; render(); };
    utter.onerror = () => { speakingIndex = null; render(); };
    speakingIndex = idx;
    window.speechSynthesis.speak(utter);
    render();
  }

  function stopListening() {
    if (activeRecognition) {
      try { activeRecognition.stop(); } catch {}
      activeRecognition = null;
    }
    isListening = false;
    render();
  }

  function startVoiceInput(onText) {
    const SR = window.SpeechRecognition || window.webkitSpeechRecognition;
    if (!SR) {
      showToast("Voice input works best in Chrome or Edge.");
      return;
    }
    stopSpeaking();
    const recognition = new SR();
    activeRecognition = recognition;
    recognition.lang = navigator.language || "en-US";
    recognition.interimResults = false;
    recognition.maxAlternatives = 1;
    isListening = true;
    render();
    recognition.onresult = (event) => {
      const spoken = event.results?.[0]?.[0]?.transcript?.trim() || "";
      isListening = false;
      activeRecognition = null;
      render();
      if (spoken) onText(spoken);
    };
    recognition.onerror = () => {
      isListening = false;
      activeRecognition = null;
      render();
      showToast("Could not hear clearly. Please try again.");
    };
    recognition.onend = () => {
      if (isListening) {
        isListening = false;
        activeRecognition = null;
        render();
      }
    };
    try {
      recognition.start();
    } catch {
      isListening = false;
      activeRecognition = null;
      render();
      showToast("Microphone is busy. Please try again.");
    }
  }

  function isLiveAiConfigured() {
    return state.aiMode === "online" && (/^https:\/\//i.test(state.aiProxyUrl) || state.geminiApiKey.length >= 16);
  }

  function assistantSystemPrompt(assistantId) {
    const roles = {
      health_info: "You are HEMIA Health Info Assistant for adults aged 40+. Explain medical terms, symptoms, and lab values in warm, simple, clear language.",
      medicine_reminder: "You are HEMIA Medicine Helper for adults aged 40+. Give practical reminders, habit tips, and general before/after food guidance.",
      wellness_guide: "You are HEMIA Wellness Guide for adults aged 40+. Offer realistic tips on daily walking, hydration, sleep, and balanced nutrition.",
      everyday_qa: "You are HEMIA Everyday Health Q&A for adults aged 40+. Give friendly, clear, practical answers to everyday wellness questions."
    };
    return `${roles[assistantId] || roles.everyday_qa} Keep replies concise (under 140 words), easy to read, and include a brief reminder to consult a qualified doctor when appropriate. Never diagnose or prescribe.`;
  }

  async function requestLiveAiReply(assistantId, history, userPrompt) {
    const recent = history.slice(-6).map((m) => ({
      role: m.role === "user" ? "user" : "model",
      parts: [{ text: String(m.text || "").slice(0, 1000) }]
    }));
    const payload = {
      systemInstruction: { parts: [{ text: assistantSystemPrompt(assistantId) }] },
      contents: [...recent, { role: "user", parts: [{ text: userPrompt }] }],
      generationConfig: { temperature: 0.6, maxOutputTokens: 360 }
    };

    if (/^https:\/\//i.test(state.aiProxyUrl)) {
      const res = await fetch(state.aiProxyUrl, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ assistantId, message: userPrompt, history: recent })
      });
      if (!res.ok) throw new Error(`Proxy error (${res.status})`);
      const data = await res.json();
      const text = data.reply || data.text || data?.candidates?.[0]?.content?.parts?.[0]?.text;
      if (!text) throw new Error("Empty proxy response");
      return String(text).trim();
    }

    const res = await fetch("https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent", {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
        "x-goog-api-key": state.geminiApiKey
      },
      body: JSON.stringify(payload)
    });
    if (!res.ok) throw new Error(`Gemini error (${res.status})`);
    const data = await res.json();
    const parts = data?.candidates?.[0]?.content?.parts;
    const text = Array.isArray(parts) ? parts.map((p) => p.text || "").join("").trim() : "";
    if (!text) throw new Error("Empty AI response");
    return text;
  }

  function generateReferenceReply(assistantId, query) {
    const q = query.toLowerCase();
    const rules = [
      { match: ["blood pressure", "bp"], text: "Blood pressure measures the force of blood pushing against artery walls as your heart pumps. For many adults, readings under 120/80 mmHg are considered normal, while consistently elevated readings (130/80 or higher) should be discussed with your doctor. Rest quietly for 5 minutes before measuring." },
      { match: ["hba1c", "a1c", "sugar", "diabetes"], text: "HbA1c reflects your average blood sugar level over the past 2–3 months. Many labs list below 5.7% as normal, 5.7%–6.4% as prediabetes, and 6.5% or higher as diabetes — your doctor will interpret your target based on your age and overall health." },
      { match: ["cholesterol", "ldl", "hdl"], text: "LDL is often called 'bad' cholesterol because excess amounts can build up in arteries. HDL is 'good' cholesterol that helps carry extra cholesterol away. Regular walking, fiber-rich foods, and limiting fried foods support healthier numbers." },
      { match: ["before", "after food", "meal", "empty stomach"], text: "Some medicines absorb best on an empty stomach (typically 30–60 minutes before eating), while others are taken with or right after food to protect your stomach lining. Always check your prescription label or ask your pharmacist." },
      { match: ["miss", "forgot", "skip"], text: "If you miss a dose, do NOT double up unless your doctor or pharmacist specifically tells you to. Check your leaflet or call your pharmacist for safe timing guidance." },
      { match: ["remember", "habit", "store", "storing"], text: "Pair medicines with a daily anchor like brushing teeth or breakfast, and keep them in a cool, dry cabinet away from bathroom steam and direct sunlight. Use HEMIA's Schedule tab to check off each dose." },
      { match: ["walk", "exercise", "step"], text: "After 40, even a brisk 20–30 minute daily walk supports heart health, joint comfort, mood, and steady blood sugar. Break it into two shorter 10–15 minute walks if that feels easier." },
      { match: ["water", "hydrat"], text: "Many adults feel best drinking water steadily throughout the day (around 6–8 glasses, adjusting for hot weather, activity, and doctor guidance). Take a few sips with every medicine check-in." },
      { match: ["sleep", "insomnia", "rest"], text: "For deeper sleep after 40: keep a steady bedtime, dim screens 45 minutes before bed, limit late afternoon caffeine, and keep the room cool and quiet." },
      { match: ["meal", "diet", "nutrition", "snack", "food"], text: "A simple balanced plate: half colorful vegetables or fruits, one quarter lean protein (dal, eggs, fish, beans, tofu), and one quarter whole grains. Smart snacks: unsalted nuts, yogurt, or sliced apple." },
      { match: ["stretch", "neck", "back", "eye", "tired", "fatigue"], text: "Try the 20-20-20 eye rule (every 20 minutes, look 20 feet away for 20 seconds) and gentle shoulder rolls. If tiredness lasts more than two weeks, ask your doctor about iron, vitamin B12, or thyroid checks." },
      { match: ["doctor", "emergency", "chest", "dizzy", "severe"], text: "Seek prompt medical care for chest pain, shortness of breath, sudden weakness or numbness, fainting, severe headache, or sudden confusion. Write down symptoms to share with a qualified doctor." }
    ];
    const found = rules.find((r) => r.match.some((k) => q.includes(k)));
    if (found) {
      return `${found.text}\n\n(Quick-reference guide — turn on Live Online AI in Settings for custom answers.)`;
    }
    const fallbacks = {
      health_info: "Try asking about blood pressure, HbA1c, cholesterol, or when to see a doctor — or enable Live Online AI in Settings for full live answers.",
      medicine_reminder: "Add, edit, and check off daily medicines in the Schedule tab. Enable Live Online AI in Settings for live personalized tips.",
      wellness_guide: "Small daily habits matter after 40! Ask about walking, water intake, sleep, or meals — or enable Live Online AI in Settings.",
      everyday_qa: "Try a starter chip below, or enable Live Online AI in Settings for full live answers."
    };
    return fallbacks[assistantId] || fallbacks.everyday_qa;
  }

  function makeDisclaimer(compact = false) {
    return el("div", { className: "disclaimer" }, [
      iconSvg("shield", "ic-sm", "var(--accent-health-deep)"),
      el("span", { text: compact ? "Supports users — does not replace doctors or professional medical advice." : DISCLAIMER })
    ]);
  }

  function makeProgressRing(percent, taken, total) {
    const r = 45;
    const c = 2 * Math.PI * r;
    const offset = c * (1 - Math.max(0, Math.min(100, percent)) / 100);
    const svg = document.createElementNS(SVG_NS, "svg");
    svg.setAttribute("width", "112");
    svg.setAttribute("height", "112");
    svg.setAttribute("viewBox", "0 0 112 112");

    const track = document.createElementNS(SVG_NS, "circle");
    track.setAttribute("class", "ring-track");
    track.setAttribute("cx", "56");
    track.setAttribute("cy", "56");
    track.setAttribute("r", String(r));

    const prog = document.createElementNS(SVG_NS, "circle");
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

  function renderOnboarding() {
    const nameInput = el("input", {
      type: "text",
      placeholder: "e.g., Margaret or David",
      maxlength: "60",
      value: state.name,
      "aria-label": "Your preferred name"
    });
    const finish = () => {
      state.name = (nameInput.value.trim() || "Friend").slice(0, 60);
      state.onboardingCompleted = true;
      saveState();
      render();
      window.scrollTo({ top: 0 });
    };
    nameInput.addEventListener("keydown", (e) => {
      if (e.key === "Enter") finish();
    });

    return el("div", { className: "stack" }, [
      el("div", { className: "glass-card hero-frame accent-glow stagger", style: "--card-accent:#38BDF8;" }, [
        el("img", { src: "./assets/welcome-hero.jpg", alt: "HEMIA calm translucent glass wellness illustration", className: "hero-img" })
      ]),
      el("div", { className: "center-text stack-sm stagger stagger-1" }, [
        el("h1", { text: "HEMIA", style: "font-size:2.3rem;" }),
        el("p", { className: "muted", text: "Your calm health & medicine companion, built for clarity after 40." })
      ]),
      el("div", { className: "feature-row stagger stagger-2" }, [
        el("div", { className: "glass-card feature-chip accent-glow", style: "--card-accent:#10B981;" }, [
          iconSvg("pill", "ic", "#10B981"),
          el("span", { text: "Daily Meds" })
        ]),
        el("div", { className: "glass-card feature-chip accent-glow", style: "--card-accent:#38BDF8;" }, [
          iconSvg("shield", "ic", "#38BDF8"),
          el("span", { text: "Clear Info" })
        ]),
        el("div", { className: "glass-card feature-chip accent-glow", style: "--card-accent:#F59E0B;" }, [
          iconSvg("sparkles", "ic", "#F59E0B"),
          el("span", { text: "4 AI Guides" })
        ])
      ]),
      el("div", { className: "glass-card accent-glow stack-sm stagger stagger-3", style: "--card-accent:#10B981;" }, [
        el("h3", { text: "How should we greet you?" }),
        el("div", { className: "field" }, nameInput)
      ]),
      el("div", { className: "stagger stagger-3" }, makeDisclaimer(false)),
      el("button", {
        type: "button",
        className: "pill-btn full stagger stagger-4",
        onClick: finish
      }, [
        iconSvg("arrowRight", "ic-sm", "#ffffff"),
        el("span", { text: "Continue to HEMIA" })
      ])
    ]);
  }

  function renderHome() {
    const meds = sortedMeds();
    const taken = getTakenSet();
    const takenCount = meds.filter((m) => taken.has(m.id)).length;
    const pct = meds.length > 0 ? Math.round((takenCount / meds.length) * 100) : 0;
    const nextMed = meds.find((m) => !taken.has(m.id)) || meds[0] || null;
    const isDarkNow = resolvedTheme() === "dark";

    const grid = el("div", { className: "assistant-grid stagger stagger-3" });
    ASSISTANTS.forEach((a) => {
      grid.appendChild(
        el(
          "button",
          {
            type: "button",
            className: "glass-card interactive accent-glow assistant-tile",
            style: `--card-accent:${a.color}; text-align:left;`,
            onClick: () => openAssistant(a.id)
          },
          [
            el("div", { className: "ai-orb sm", style: `--orb-color:${a.color};` }, iconSvg(a.icon, "ic-sm", "#ffffff")),
            el("div", { className: "stack-sm", style: "gap:3px;" }, [
              el("h3", { text: a.title }),
              el("p", { className: "subtle", text: a.subtitle })
            ])
          ]
        )
      );
    });

    const nextCard = nextMed
      ? el("div", { className: "glass-card accent-glow stagger stagger-2", style: "--card-accent:#10B981;" }, [
          el("div", { className: "row-between" }, [
            el("div", { className: "grow" }, [
              el("p", { className: "subtle", text: taken.has(nextMed.id) ? "All caught up for today" : "Next reminder" }),
              el("h2", { text: nextMed.name }),
              el("p", { className: "muted", text: `${nextMed.dosage} · ${formatTime(nextMed.time)} · ${nextMed.meal}` })
            ]),
            el("button", {
              type: "button",
              className: `check-circle ${taken.has(nextMed.id) ? "taken" : ""}`,
              "aria-label": taken.has(nextMed.id) ? `Mark ${nextMed.name} pending` : `Mark ${nextMed.name} taken`,
              onClick: () => toggleTaken(nextMed.id)
            }, iconSvg("check", "ic", "currentColor"))
          ])
        ])
      : el("div", { className: "glass-card interactive accent-glow stagger stagger-2", style: "--card-accent:#10B981;", onClick: () => openMedModal(null) }, [
          el("div", { className: "row-between" }, [
            el("div", { className: "grow" }, [
              el("h3", { text: "Add your first medicine" }),
              el("p", { className: "subtle", text: "Track daily doses and meal instructions privately on this device." })
            ]),
            el("span", { className: "icon-btn", "aria-hidden": "true" }, iconSvg("plus", "ic", "var(--accent-meds)"))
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
          "aria-label": "Toggle theme",
          onClick: () => {
            state.themeMode = isDarkNow ? "light" : "dark";
            saveState();
            applyPreferences();
            render();
          }
        }, iconSvg(isDarkNow ? "sun" : "moon", "ic", "currentColor"))
      ]),
      el("div", { className: "glass-card accent-glow stagger stagger-1", style: "--card-accent:#10B981;" }, [
        el("div", { className: "row" }, [
          makeProgressRing(pct, takenCount, meds.length),
          el("div", { className: "stack-sm grow" }, [
            el("h2", { text: "Today's Progress" }),
            el("p", {
              className: "muted",
              text: meds.length === 0
                ? "No medicines scheduled yet. Tap below to add your routine."
                : takenCount === meds.length
                  ? "Wonderful job — every dose is checked off today!"
                  : `${meds.length - takenCount} dose(s) remaining today.`
            }),
            el("button", {
              type: "button",
              className: "pill-btn secondary",
              style: "min-height:44px; width:fit-content; padding:0 16px;",
              text: "Open Schedule",
              onClick: () => switchTab("schedule")
            })
          ])
        ])
      ]),
      nextCard,
      el("p", { className: "section-title stagger stagger-3", text: "Your 4 AI Assistants" }),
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
        el("div", { className: "glass-card stagger center-text", style: "padding:26px 20px;" }, [
          el("img", { src: "./assets/empty-meds.jpg", alt: "No medicines scheduled illustration", className: "empty-art" }),
          el("h2", { text: "No medicines scheduled" }),
          el("p", { className: "muted", text: "Add your daily medicines with dose time and food notes. Saved locally on this device.", style: "margin-top:6px;" }),
          el("button", {
            type: "button",
            className: "pill-btn",
            style: "margin-top:16px;",
            onClick: () => openMedModal(null)
          }, [iconSvg("plus", "ic-sm", "#ffffff"), el("span", { text: "Add Medicine" })])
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
                onClick: () => toggleTaken(m.id)
              }, iconSvg("check", "ic", "currentColor")),
              el("div", { className: "grow", style: "cursor:pointer;", onClick: () => openMedModal(m) }, [
                el("h3", { className: `med-name ${isTaken ? "taken" : ""}`, text: m.name }),
                el("div", { className: "med-meta", text: `${m.dosage} · ${formatTime(m.time)} · ${m.meal}` }),
                m.notes ? el("p", { className: "subtle", text: m.notes, style: "margin-top:2px;" }) : null
              ]),
              el("button", {
                type: "button",
                className: "icon-btn",
                "aria-label": `Edit ${m.name}`,
                onClick: () => openMedModal(m)
              }, iconSvg("edit", "ic-sm", "currentColor"))
            ])
          ])
        );
      });
    }

    return el("div", { className: "stack" }, [
      el("div", { className: "row-between" }, [
        el("div", {}, [
          el("h1", { text: "Schedule" }),
          el("p", { className: "subtle", text: "Tap circle to check off today's dose" })
        ]),
        el("button", {
          type: "button",
          className: "pill-btn",
          style: "min-height:48px; padding:0 18px;",
          onClick: () => openMedModal(null)
        }, [iconSvg("plus", "ic-sm", "#ffffff"), el("span", { text: "Add" })])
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
            el("div", { className: "ai-orb", style: `--orb-color:${a.color};` }, iconSvg(a.icon, "ic", "#ffffff")),
            el("div", { className: "grow" }, [
              el("h2", { text: a.title }),
              el("p", { className: "muted", text: a.subtitle }),
              count > 0 ? el("p", { className: "subtle", text: `${count} saved message(s)` }) : null
            ]),
            iconSvg("chevronRight", "ic", "var(--ink-3)")
          ])
        ]
      );
    });

    return el("div", { className: "stack" }, [
      el("div", {}, [
        el("h1", { text: "AI Health Hub" }),
        el("p", { className: "muted", text: "Talk or type with any assistant for clear guidance." })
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
        el("div", { className: "glass-card accent-glow center-text", style: `--card-accent:${a.color}; padding:22px;` }, [
          el("div", { className: "ai-orb lg", style: `--orb-color:${a.color}; margin:0 auto 12px;` }, iconSvg(a.icon, "ic", "#ffffff")),
          el("h2", { text: `Ask ${a.title}` }),
          el("p", { className: "muted", text: "Tap the mic to speak, pick a starter question below, or type in plain language.", style: "margin-top:6px;" })
        ])
      );
    } else {
      history.forEach((msg, idx) => {
        const isSpeakingThis = speakingIndex === idx;
        messagesBox.appendChild(
          el("div", { className: `bubble ${msg.role}`, style: `--chat-accent:${a.color};` }, [
            el("div", { text: msg.text }),
            msg.role === "model"
              ? el("button", {
                  type: "button",
                  className: "speak-btn",
                  onClick: () => toggleSpeak(idx, msg.text)
                }, [
                  iconSvg(isSpeakingThis ? "stop" : "speaker", "ic-sm", "currentColor"),
                  el("span", { text: isSpeakingThis ? "Stop" : "Listen" })
                ])
              : null
          ])
        );
      });
    }

    if (isAiThinking) {
      messagesBox.appendChild(el("div", { className: "bubble model", text: "Preparing a clear answer…" }));
    }

    const chips = el("div", { className: "chips-row", style: `--chat-accent:${a.color};` });
    a.chips.forEach((label) => {
      chips.appendChild(
        el("button", { type: "button", className: "chip", text: label, onClick: () => sendChat(a.id, label) })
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
          onClick: () => {
            stopListening();
            stopSpeaking();
            activeAssistantId = null;
            render();
          }
        }, iconSvg("back", "ic", "currentColor")),
        el("div", { className: "ai-orb sm", style: `--orb-color:${a.color};` }, iconSvg(a.icon, "ic-sm", "#ffffff")),
        el("div", { className: "grow" }, [
          el("h2", { text: a.title }),
          el("p", {
            className: "subtle",
            text: isListening
              ? "Listening to you…"
              : isAiThinking
                ? "Thinking online…"
                : isLiveAiConfigured()
                  ? "Live AI · Online"
                  : "Quick-reference guide · Enable Live AI in Settings"
          })
        ]),
        history.length > 0
          ? el("button", {
              type: "button",
              className: "icon-btn",
              "aria-label": "Clear chat",
              onClick: () => {
                stopSpeaking();
                state.chats[a.id] = [];
                saveState();
                render();
                showToast("Chat cleared");
              }
            }, iconSvg("trash", "ic-sm", "currentColor"))
          : null
      ]),
      makeDisclaimer(true),
      messagesBox,
      isListening
        ? el("div", { className: "glass-card accent-glow voice-card", style: `--card-accent:${a.color};` }, [
            el("div", { className: "voice-pulse" }, iconSvg("mic", "ic", a.color)),
            el("div", { className: "grow" }, [
              el("h3", { text: "Listening… speak naturally" }),
              el("p", { className: "subtle", text: "Tap Stop when finished." })
            ]),
            el("button", {
              type: "button",
              className: "pill-btn secondary",
              style: "min-height:42px; padding:0 14px;",
              text: "Stop",
              onClick: stopListening
            })
          ])
        : chips,
      el("div", { className: "chat-input-bar" }, [
        el("button", {
          type: "button",
          className: "icon-btn",
          style: `background:color-mix(in srgb, ${a.color} 16%, transparent); border:none; color:${a.color};`,
          "aria-label": isListening ? "Stop listening" : "Speak your question",
          onClick: () => {
            if (isListening) stopListening();
            else startVoiceInput((spoken) => sendChat(a.id, spoken));
          }
        }, iconSvg(isListening ? "stop" : "mic", "ic-sm", "currentColor")),
        input,
        el("button", {
          type: "button",
          className: "icon-btn",
          style: `background:${a.color}; color:#fff; border:none;`,
          "aria-label": "Send message",
          onClick: () => {
            if (!input.value.trim()) return;
            const txt = input.value.trim();
            input.value = "";
            sendChat(a.id, txt);
          }
        }, iconSvg("send", "ic-sm", "#ffffff"))
      ])
    ]);
  }

  async function sendChat(assistantId, rawText) {
    const clean = String(rawText || "").trim().slice(0, 500);
    if (!clean || isAiThinking) return;
    if (!Array.isArray(state.chats[assistantId])) state.chats[assistantId] = [];
    const prior = [...state.chats[assistantId]];
    state.chats[assistantId].push({ role: "user", text: clean });
    saveState();

    if (isLiveAiConfigured()) {
      isAiThinking = true;
      render();
      window.scrollTo({ top: document.body.scrollHeight, behavior: "smooth" });
      try {
        const liveReply = await requestLiveAiReply(assistantId, prior, clean);
        state.chats[assistantId].push({ role: "model", text: liveReply });
        saveState();
        isAiThinking = false;
        render();
        window.scrollTo({ top: document.body.scrollHeight, behavior: "smooth" });
        if (state.autoSpeak) toggleSpeak(state.chats[assistantId].length - 1, liveReply);
        return;
      } catch {
        isAiThinking = false;
        showToast("Live AI unavailable — showing quick-reference guide.");
      }
    }

    const reply = generateReferenceReply(assistantId, clean);
    state.chats[assistantId].push({ role: "model", text: reply });
    saveState();
    render();
    window.scrollTo({ top: document.body.scrollHeight, behavior: "smooth" });
    if (state.autoSpeak) toggleSpeak(state.chats[assistantId].length - 1, reply);
  }

  function openAssistant(id) {
    activeAssistantId = id;
    activeTab = "assistants";
    render();
    window.scrollTo({ top: 0 });
  }

  function buildOnlineConfigFields() {
    const keyInput = el("input", {
      type: "password",
      value: state.geminiApiKey,
      placeholder: "Paste your Gemini API key (stored locally)",
      maxlength: "160",
      autocomplete: "off",
      "aria-label": "Gemini API key"
    });
    const proxyInput = el("input", {
      type: "url",
      value: state.aiProxyUrl,
      placeholder: "Or HTTPS backend proxy URL (optional)",
      maxlength: "300",
      autocomplete: "off",
      "aria-label": "Optional HTTPS AI proxy URL"
    });

    return el("div", { className: "stack-sm", style: "margin-top:6px;" }, [
      el("div", { className: "field" }, [el("label", { text: "Personal Gemini API Key (optional)" }), keyInput]),
      el("div", { className: "field" }, [el("label", { text: "Or Custom HTTPS Proxy URL (optional)" }), proxyInput]),
      el("button", {
        type: "button",
        className: "pill-btn full",
        text: "Save Online AI Settings",
        onClick: () => {
          const rawProxy = proxyInput.value.trim().slice(0, 300);
          if (rawProxy && !/^https:\/\//i.test(rawProxy)) {
            showToast("Proxy URL must start with https://");
            return;
          }
          state.geminiApiKey = keyInput.value.trim().slice(0, 160);
          state.aiProxyUrl = rawProxy;
          saveState();
          showToast(isLiveAiConfigured() ? "Live Online AI connected!" : "Saved — enter a key or proxy URL.");
          render();
        }
      }),
      el("p", { className: "subtle", text: "Keys stay only inside this browser's localStorage and are never pushed to GitHub." })
    ]);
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
        el("p", { className: "muted", text: "Personalize readability, glass lighting, and AI mode." })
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
        el("div", { className: "segmented-3" }, [
          ["system", "System"],
          ["light", "Pearl Glass"],
          ["dark", "Midnight"]
        ].map(([mode, label]) =>
          el("button", {
            type: "button",
            className: `seg-btn ${state.themeMode === mode ? "active" : ""}`,
            text: label,
            onClick: () => {
              state.themeMode = mode;
              saveState();
              applyPreferences();
              render();
            }
          })
        ))
      ]),
      el("div", { className: "glass-card stack-sm" }, [
        el("h3", { text: "Text Size" }),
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
          el("h3", { text: "Reduced Motion" }),
          el("p", { className: "subtle", text: "Pause background aura drift and soften bounce effects." })
        ]),
        el("button", {
          type: "button",
          className: `seg-btn ${state.reducedMotion ? "active" : ""}`,
          style: "min-width:74px;",
          text: state.reducedMotion ? "On" : "Off",
          onClick: () => {
            state.reducedMotion = !state.reducedMotion;
            saveState();
            applyPreferences();
            render();
          }
        })
      ]),
      el("div", { className: "glass-card row-between" }, [
        el("div", { className: "grow" }, [
          el("h3", { text: "Read AI Replies Aloud" }),
          el("p", { className: "subtle", text: "Automatically speak assistant answers at a calm pace." })
        ]),
        el("button", {
          type: "button",
          className: `seg-btn ${state.autoSpeak ? "active" : ""}`,
          style: "min-width:74px;",
          text: state.autoSpeak ? "On" : "Off",
          onClick: () => {
            state.autoSpeak = !state.autoSpeak;
            if (!state.autoSpeak) stopSpeaking();
            saveState();
            render();
          }
        })
      ]),
      el("div", { className: "glass-card stack-sm" }, [
        el("h3", { text: "Online Live AI (Optional)" }),
        el("p", {
          className: "subtle",
          text: isLiveAiConfigured()
            ? "Connected — your 4 assistants answer live online."
            : "Add your personal Gemini API key or an HTTPS proxy URL for live answers."
        }),
        el("div", { className: "segmented" }, [
          el("button", {
            type: "button",
            className: `seg-btn ${state.aiMode === "offline" ? "active" : ""}`,
            text: "Offline Guide",
            onClick: () => { state.aiMode = "offline"; saveState(); render(); }
          }),
          el("button", {
            type: "button",
            className: `seg-btn ${state.aiMode === "online" ? "active" : ""}`,
            text: "Live Online AI",
            onClick: () => { state.aiMode = "online"; saveState(); render(); }
          })
        ]),
        state.aiMode === "online" ? buildOnlineConfigFields() : null
      ]),
      makeDisclaimer(false),
      el("button", {
        type: "button",
        className: "pill-btn danger full",
        text: "Reset Local Browser Data",
        onClick: () => {
          localStorage.removeItem(STORAGE_KEY);
          localStorage.removeItem("hemia_web_pwa_v1");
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
      ["After food", "After food"],
      ["Before food", "Before food"],
      ["With food", "With food"],
      ["Any time", "Any time"]
    ].map(([val, label]) => el("option", { value: val, text: label, selected: (existing?.meal || "After food") === val ? "selected" : null })));
    const notesEl = el("textarea", { maxlength: "240", placeholder: "Optional notes..." }, existing?.notes || "");

    const closeModal = () => {
      modalRoot.textContent = "";
      modalRoot.classList.add("hidden");
    };

    const sheet = el("div", { className: "glass-card modal-sheet stack" }, [
      el("div", { className: "row-between" }, [
        el("h2", { text: isEdit ? "Edit Medicine" : "Add Medicine" }),
        el("button", { type: "button", className: "icon-btn", "aria-label": "Close", onClick: closeModal }, iconSvg("close", "ic-sm", "currentColor"))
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
            if (isEdit) state.medicines = state.medicines.map((m) => (m.id === record.id ? record : m));
            else state.medicines.push(record);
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
    modalRoot.onclick = (e) => { if (e.target === modalRoot) closeModal(); };
  }

  function switchTab(tab) {
    activeTab = tab;
    activeAssistantId = null;
    stopListening();
    stopSpeaking();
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
    navWrap.classList.toggle("hidden", !state.onboardingCompleted || Boolean(activeAssistantId));
  }

  function render() {
    applyPreferences();
    updateNav();
    appRoot.textContent = "";
    if (!state.onboardingCompleted) {
      appRoot.appendChild(renderOnboarding());
    } else if (activeAssistantId) {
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

  if (window.matchMedia) {
    window.matchMedia("(prefers-color-scheme: dark)").addEventListener("change", () => {
      if (state.themeMode === "system") applyPreferences();
    });
  }

  if ("serviceWorker" in navigator) {
    window.addEventListener("load", () => {
      navigator.serviceWorker.register("./sw.js").catch(() => {});
    });
  }

  render();
})();
