// ============================================================================
// QUARKILANDIA — Motor de Juegos Infantiles EX378
// ============================================================================

const STORAGE_KEY = 'quarkilandia_ex378_v1';

const state = loadState();
let activeMode = 'home';
let selectedWorld = 'all';

// Transient game states
let memGame = null;
let builderState = null;
let bugState = null;
let quizState = null;
let albumTab = 'cards'; // 'cards' | 'stickers'
let albumSearch = '';

function defaultState() {
  return {
    xp: 0,
    sound: true,
    masteredCards: [],
    unlockedStickers: [],
    stats: {
      memoryWins: 0,
      builderWins: 0,
      bugsSquashed: 0,
      bestStreak: 0
    }
  };
}

function loadState() {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    if (!raw) return defaultState();
    const parsed = JSON.parse(raw);
    return {
      ...defaultState(),
      ...parsed,
      stats: { ...defaultState().stats, ...(parsed.stats || {}) }
    };
  } catch {
    return defaultState();
  }
}

function saveState() {
  try {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(state));
  } catch {
    // ignore storage quota errors
  }
  updateHud();
}

// ---------- SAFE HTML ESCAPING ----------
function esc(str) {
  return String(str)
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;');
}

function shuffle(arr) {
  const copy = [...arr];
  for (let i = copy.length - 1; i > 0; i--) {
    const j = Math.floor(Math.random() * (i + 1));
    [copy[i], copy[j]] = [copy[j], copy[i]];
  }
  return copy;
}

// ---------- PLAYFUL WEB AUDIO SOUNDS ----------
let audioCtx = null;
function playSound(type) {
  if (!state.sound) return;
  try {
    if (!audioCtx) {
      const Ctx = window.AudioContext || window.webkitAudioContext;
      if (!Ctx) return;
      audioCtx = new Ctx();
    }
    const now = audioCtx.currentTime;
    const playTone = (freq, dur, delay = 0, wave = 'sine', gainVal = 0.12) => {
      const osc = audioCtx.createOscillator();
      const gain = audioCtx.createGain();
      osc.type = wave;
      osc.frequency.setValueAtTime(freq, now + delay);
      gain.gain.setValueAtTime(gainVal, now + delay);
      gain.gain.exponentialRampToValueAtTime(0.001, now + delay + dur);
      osc.connect(gain);
      gain.connect(audioCtx.destination);
      osc.start(now + delay);
      osc.stop(now + delay + dur);
    };

    if (type === 'pop') {
      playTone(520, 0.08, 0, 'triangle', 0.1);
    } else if (type === 'good') {
      playTone(523.25, 0.12, 0, 'sine', 0.12);
      playTone(659.25, 0.16, 0.09, 'sine', 0.13);
    } else if (type === 'bad') {
      playTone(260, 0.14, 0, 'sawtooth', 0.08);
      playTone(195, 0.2, 0.1, 'sawtooth', 0.08);
    } else if (type === 'win') {
      playTone(523.25, 0.12, 0, 'triangle', 0.14);
      playTone(659.25, 0.12, 0.1, 'triangle', 0.14);
      playTone(783.99, 0.14, 0.2, 'triangle', 0.14);
      playTone(1046.5, 0.3, 0.32, 'triangle', 0.16);
    }
  } catch {
    // ignore audio errors
  }
}

// ---------- CONFETTI & TOASTS ----------
function launchConfetti(count = 36) {
  const colors = ['#38BDF8', '#FACC15', '#4ADE80', '#FB7185', '#A78BFA', '#FB923C'];
  for (let i = 0; i < count; i++) {
    const el = document.createElement('div');
    el.className = 'confetti-piece';
    el.style.left = Math.random() * 100 + 'vw';
    el.style.background = colors[i % colors.length];
    el.style.animationDelay = (Math.random() * 0.4) + 's';
    el.style.transform = `rotate(${Math.random() * 360}deg)`;
    document.body.appendChild(el);
    setTimeout(() => el.remove(), 2200);
  }
}

function showToast(msg) {
  const existing = document.querySelector('.toast');
  if (existing) existing.remove();
  const el = document.createElement('div');
  el.className = 'toast';
  el.textContent = msg;
  document.body.appendChild(el);
  setTimeout(() => el.remove(), 3000);
}

// ---------- XP, LEVELS & STICKERS ----------
function addXp(amount, reason = '') {
  state.xp += amount;
  checkStickers();
  saveState();
  if (reason) showToast(`+${amount} XP ⚡ ${reason}`);
}

function checkStickers() {
  let newlyUnlocked = [];
  for (const s of STICKERS) {
    if (state.unlockedStickers.includes(s.id)) continue;
    let earned = false;
    if (s.reqXp && state.xp >= s.reqXp) earned = true;
    if (s.reqAction === 'memory_win' && state.stats.memoryWins >= 1) earned = true;
    if (s.reqAction === 'builder_win' && state.stats.builderWins >= 1) earned = true;
    if (s.reqAction === 'bugs_3' && state.stats.bugsSquashed >= 3) earned = true;
    if (s.reqAction === 'streak_5' && state.stats.bestStreak >= 5) earned = true;
    if (s.reqWorld) {
      const worldCards = FLASHCARDS.filter(c => c.world === s.reqWorld).map(c => c.id);
      const masteredInWorld = worldCards.filter(id => state.masteredCards.includes(id)).length;
      if (masteredInWorld >= s.reqCount) earned = true;
    }
    if (earned) {
      state.unlockedStickers.push(s.id);
      newlyUnlocked.push(s);
    }
  }
  if (newlyUnlocked.length > 0) {
    playSound('win');
    launchConfetti(42);
    showToast(`🏅 ¡Nuevo Sticker! ${newlyUnlocked[0].emoji} ${newlyUnlocked[0].name}`);
  }
}

function updateHud() {
  const level = Math.floor(state.xp / 60) + 1;
  document.getElementById('hudLevel').textContent = `🌟 Nivel ${level}`;
  document.getElementById('hudXp').textContent = `⚡ ${state.xp} XP`;
  document.getElementById('hudStickers').textContent = `🏅 ${state.unlockedStickers.length}/${STICKERS.length} Stickers`;
  document.getElementById('soundToggleBtn').textContent = state.sound ? '🔊 Sonido' : '🔇 Silencio';
}

// ---------- NAVIGATION ----------
function setMode(mode, worldOverride = null) {
  activeMode = mode;
  if (worldOverride !== null) selectedWorld = worldOverride;
  document.querySelectorAll('.mode-tab').forEach(btn => {
    btn.classList.toggle('active', btn.dataset.mode === mode);
  });

  if (mode === 'memory') initMemoryGame();
  if (mode === 'builder' && !builderState) initBuilder(0);
  if (mode === 'bughunt' && !bugState) initBugHunt();
  if (mode === 'quiz' && !quizState) initQuiz();

  render();
}

function renderWorldFilters(onChangeFnName) {
  const chips = [
    `<button class="world-chip ${selectedWorld === 'all' ? 'active' : ''}" onclick="${onChangeFnName}('all')">🌈 Todos los Mundos</button>`,
    ...WORLDS.map(w =>
      `<button class="world-chip ${selectedWorld === w.id ? 'active' : ''}" onclick="${onChangeFnName}('${w.id}')">${w.emoji} ${esc(w.name)}</button>`
    )
  ];
  return `<div class="world-filters">${chips.join('')}</div>`;
}

// ============================================================================
// VIEW 1: MAPA DEL PARQUE (HOME)
// ============================================================================
function renderHome() {
  const totalCards = FLASHCARDS.length;
  const masteredCount = state.masteredCards.length;
  const pct = Math.round((masteredCount / totalCards) * 100);

  return `
    <div class="hero-card">
      <svg class="hero-mascot" viewBox="0 0 120 120" fill="none" xmlns="http://www.w3.org/2000/svg">
        <circle cx="60" cy="64" r="46" fill="#38BDF8" stroke="#0284C7" stroke-width="5"/>
        <polygon points="24,38 38,14 48,36" fill="#38BDF8" stroke="#0284C7" stroke-width="4" stroke-linejoin="round"/>
        <polygon points="96,38 82,14 72,36" fill="#38BDF8" stroke="#0284C7" stroke-width="4" stroke-linejoin="round"/>
        <ellipse cx="60" cy="30" rx="34" ry="10" fill="#E11D48" stroke="#881337" stroke-width="3.5"/>
        <path d="M36 28 C38 12, 82 12, 84 28 Z" fill="#FB7185" stroke="#881337" stroke-width="3.5"/>
        <rect x="40" y="22" width="40" height="5" rx="2.5" fill="#1E293B"/>
        <ellipse cx="60" cy="76" rx="30" ry="24" fill="#FFFDF4"/>
        <circle cx="44" cy="56" r="8" fill="#1E293B"/>
        <circle cx="76" cy="56" r="8" fill="#1E293B"/>
        <circle cx="46" cy="53" r="3" fill="#FFF"/>
        <circle cx="78" cy="53" r="3" fill="#FFF"/>
        <ellipse cx="32" cy="65" rx="6" ry="4" fill="#FDA4AF"/>
        <ellipse cx="88" cy="65" rx="6" ry="4" fill="#FDA4AF"/>
        <path d="M49 67 Q60 77 71 67" stroke="#1E293B" stroke-width="4" stroke-linecap="round" fill="none"/>
        <circle cx="60" cy="88" r="11" fill="#FACC15" stroke="#CA8A04" stroke-width="3"/>
        <text x="60" y="93" text-anchor="middle" font-family="Fredoka, sans-serif" font-weight="700" font-size="14" fill="#422006">@</text>
      </svg>
      <div class="hero-text">
        <h2>¡Hola explorador! Bienvenido a Quarkilandia 🎢</h2>
        <p>
          Aquí memorizarás jugando <strong>todas las anotaciones, propiedades de <code>application.properties</code>, extensiones de Maven y trampas</strong> de tus proyectos <em>Simulacro 1</em>, <em>Simulacro 2</em> y <em>Smart Parks</em>.
        </p>
        <div class="speech-bubble">
          💬 Quarky dice: "Llevas <strong>${masteredCount}/${totalCards}</strong> tarjetas dominadas (${pct}%) y <strong>${state.unlockedStickers.length}/${STICKERS.length}</strong> stickers. ¡Elige un mundo o un minijuego!"
        </div>
      </div>
      <div style="display:flex; flex-direction:column; gap:10px;">
        <button class="btn-toy btn-yellow" onclick="setMode('memory', 'all')">🃏 Jugar Parejas</button>
        <button class="btn-toy btn-green" onclick="setMode('builder', 'all')">🧩 Armar Código</button>
        <button class="btn-toy btn-pink" onclick="setMode('bughunt', 'all')">🐛 Atrapar Bichos</button>
        <button class="btn-toy btn-purple" onclick="setMode('podcast', 'all')">🎙️ Escuchar Podcast</button>
      </div>
    </div>

    <h2 style="margin: 0 0 14px; font-size: 1.5rem;">🗺️ Los 6 Mundos Mágicos del EX378</h2>
    <div class="worlds-grid">
      ${WORLDS.map(w => {
        const cards = FLASHCARDS.filter(c => c.world === w.id);
        const done = cards.filter(c => state.masteredCards.includes(c.id)).length;
        const wpct = cards.length ? Math.round((done / cards.length) * 100) : 0;
        return `
          <article class="world-card" style="--w-color:${w.colorDark}; --w-bg:${w.bgLight};">
            <div class="world-card-head">
              <div class="world-icon">${w.emoji}</div>
              <div>
                <h3>${esc(w.name)}</h3>
                <p class="world-sub">${esc(w.subtitle)}</p>
              </div>
            </div>
            <p class="world-story">${esc(w.story)}</p>
            <div>
              <div style="display:flex; justify-content:space-between; font-size:0.82rem; font-weight:800; margin-bottom:4px;">
                <span>Dominio del mundo</span>
                <span>${done}/${cards.length} ⭐</span>
              </div>
              <div class="progress-track"><div class="progress-fill" style="width:${wpct}%"></div></div>
            </div>
            <div class="world-actions">
              <button class="btn-toy btn-blue btn-sm" onclick="setMode('album', '${w.id}')">📖 Cuentos</button>
              <button class="btn-toy btn-yellow btn-sm" onclick="setMode('memory', '${w.id}')">🃏 Parejas</button>
              <button class="btn-toy btn-purple btn-sm" onclick="startWorldQuiz('${w.id}')">🚀 Quiz</button>
            </div>
          </article>
        `;
      }).join('')}
    </div>
  `;
}

// ============================================================================
// VIEW 2: PAREJAS MÁGICAS (MEMORY MATCH)
// ============================================================================
function initMemoryGame(pairCount = 6) {
  let pool = selectedWorld === 'all'
    ? FLASHCARDS
    : FLASHCARDS.filter(c => c.world === selectedWorld);
  if (pool.length < 4) pool = FLASHCARDS;
  const chosen = shuffle(pool).slice(0, Math.min(pairCount, pool.length));

  const deck = [];
  chosen.forEach(item => {
    deck.push({ uid: item.id + '-t', pairId: item.id, isTerm: true, text: item.term, kind: item.kind });
    deck.push({ uid: item.id + '-d', pairId: item.id, isTerm: false, text: item.shortDesc, kind: item.kind });
  });

  memGame = {
    pairCount: chosen.length,
    cards: shuffle(deck),
    flipped: [],
    matched: [],
    moves: 0,
    locked: false,
    won: false
  };
}

function changeMemoryWorld(worldId) {
  selectedWorld = worldId;
  initMemoryGame(memGame ? memGame.pairCount : 6);
  render();
}

function setMemorySize(size) {
  initMemoryGame(size);
  render();
}

function flipMemCard(idx) {
  if (!memGame || memGame.locked || memGame.won) return;
  const card = memGame.cards[idx];
  if (memGame.matched.includes(card.pairId) || memGame.flipped.includes(idx)) return;

  playSound('pop');
  memGame.flipped.push(idx);
  render();

  if (memGame.flipped.length === 2) {
    memGame.moves++;
    memGame.locked = true;
    const [i1, i2] = memGame.flipped;
    const c1 = memGame.cards[i1];
    const c2 = memGame.cards[i2];

    if (c1.pairId === c2.pairId && c1.isTerm !== c2.isTerm) {
      setTimeout(() => {
        memGame.matched.push(c1.pairId);
        memGame.flipped = [];
        memGame.locked = false;
        playSound('good');
        if (memGame.matched.length === memGame.pairCount) {
          memGame.won = true;
          state.stats.memoryWins++;
          playSound('win');
          launchConfetti(48);
          addXp(memGame.pairCount * 8, '¡Completaste Parejas Mágicas!');
        }
        render();
      }, 420);
    } else {
      setTimeout(() => {
        memGame.flipped = [];
        memGame.locked = false;
        playSound('bad');
        render();
      }, 950);
    }
  }
}

function renderMemory() {
  if (!memGame) initMemoryGame(6);
  return `
    <div class="game-panel">
      <div class="game-header">
        <div>
          <h2>🃏 Parejas Mágicas</h2>
          <p style="margin:4px 0 0; color:var(--ink-soft); font-weight:700;">
            Empareja cada <code>@Anotación</code> o propiedad con su superpoder secreto.
          </p>
        </div>
        <div style="display:flex; gap:8px; align-items:center; flex-wrap:wrap;">
          <span class="pill">🎯 Parejas: ${memGame.matched.length}/${memGame.pairCount}</span>
          <span class="pill">👣 Movimientos: ${memGame.moves}</span>
          <button class="btn-toy btn-white btn-sm" onclick="setMemorySize(6)">6 Parejas</button>
          <button class="btn-toy btn-white btn-sm" onclick="setMemorySize(8)">8 Parejas</button>
          <button class="btn-toy btn-yellow btn-sm" onclick="initMemoryGame(${memGame.pairCount}); render();">🔄 Nuevo</button>
        </div>
      </div>

      ${renderWorldFilters('changeMemoryWorld')}

      ${memGame.won ? `
        <div class="feedback-box feedback-ok" style="margin-bottom:18px; display:flex; align-items:center; justify-content:space-between; flex-wrap:wrap; gap:12px;">
          <div>🎉 <strong>¡MEMORIA DE ELEFANTE!</strong> Encontraste las ${memGame.pairCount} parejas en ${memGame.moves} movimientos.</div>
          <button class="btn-toy btn-green btn-sm" onclick="initMemoryGame(${memGame.pairCount}); render();">Jugar otra vez 🚀</button>
        </div>
      ` : ''}

      <div class="memory-grid">
        ${memGame.cards.map((c, idx) => {
          const isMatched = memGame.matched.includes(c.pairId);
          const isFlipped = memGame.flipped.includes(idx);
          return `
            <div class="mem-card ${isFlipped ? 'flipped' : ''} ${isMatched ? 'matched' : ''}" onclick="flipMemCard(${idx})">
              <div class="mem-card-inner">
                <div class="mem-face mem-front">
                  <span>✨</span>
                  <small>${c.isTerm ? 'CÓDIGO' : 'PODER'}</small>
                </div>
                <div class="mem-face mem-back ${c.isTerm ? 'is-term' : ''}">
                  ${esc(c.text)}
                </div>
              </div>
            </div>
          `;
        }).join('')}
      </div>
    </div>
  `;
}

// ============================================================================
// VIEW 3: ARMA EL CÓDIGO (CODE STICKER BUILDER)
// ============================================================================
function initBuilder(puzzleIdx = 0) {
  const puzzle = BUILDER_PUZZLES[puzzleIdx];
  const tray = shuffle([...puzzle.answers, ...puzzle.distractors]);
  builderState = {
    puzzleIdx,
    placed: Array(puzzle.answers.length).fill(null),
    selectedSlot: 0,
    tray,
    checked: false,
    solved: false
  };
}

function selectBuilderSlot(slotIdx) {
  if (!builderState || builderState.solved) return;
  playSound('pop');
  if (builderState.placed[slotIdx] !== null) {
    builderState.placed[slotIdx] = null;
    builderState.checked = false;
  }
  builderState.selectedSlot = slotIdx;
  render();
}

function placeSticker(stickerText) {
  if (!builderState || builderState.solved) return;
  playSound('pop');
  let target = builderState.selectedSlot;
  if (target === null || builderState.placed[target] !== null) {
    target = builderState.placed.findIndex(v => v === null);
  }
  if (target === -1) return;
  builderState.placed[target] = stickerText;
  builderState.checked = false;
  const nextEmpty = builderState.placed.findIndex(v => v === null);
  builderState.selectedSlot = nextEmpty !== -1 ? nextEmpty : target;
  render();
}

function checkBuilder() {
  const puzzle = BUILDER_PUZZLES[builderState.puzzleIdx];
  builderState.checked = true;
  const allRight = puzzle.answers.every((ans, i) => builderState.placed[i] === ans);
  if (allRight) {
    if (!builderState.solved) {
      builderState.solved = true;
      state.stats.builderWins++;
      playSound('win');
      launchConfetti(40);
      addXp(35, '¡Código armado a la perfección!');
    }
  } else {
    playSound('bad');
  }
  render();
}

function giveBuilderHint() {
  const puzzle = BUILDER_PUZZLES[builderState.puzzleIdx];
  const wrongOrEmpty = puzzle.answers.findIndex((ans, i) => builderState.placed[i] !== ans);
  if (wrongOrEmpty === -1) return;
  playSound('good');
  builderState.placed[wrongOrEmpty] = puzzle.answers[wrongOrEmpty];
  builderState.checked = false;
  const nextEmpty = builderState.placed.findIndex(v => v === null);
  builderState.selectedSlot = nextEmpty !== -1 ? nextEmpty : wrongOrEmpty;
  showToast('💡 ¡Quarky pegó un sticker por ti!');
  render();
}

function renderBuilder() {
  if (!builderState) initBuilder(0);
  const puzzle = BUILDER_PUZZLES[builderState.puzzleIdx];

  const renderSlot = (slotIdx) => {
    const val = builderState.placed[slotIdx];
    const isSel = builderState.selectedSlot === slotIdx && !builderState.solved;
    let cls = 'code-slot';
    if (val) cls += ' filled';
    if (isSel) cls += ' selected';
    if (builderState.checked && val) {
      cls += val === puzzle.answers[slotIdx] ? ' correct' : ' wrong';
    }
    return `<span class="${cls}" onclick="selectBuilderSlot(${slotIdx})" title="Clic para elegir o quitar sticker">${val ? esc(val) : '📌 [ Pega sticker #' + (slotIdx + 1) + ' ]'}</span>`;
  };

  return `
    <div class="game-panel">
      <div class="game-header">
        <div>
          <h2>🧩 Arma el Código con Stickers</h2>
          <p style="margin:4px 0 0; color:var(--ink-soft); font-weight:700;">
            Toca un sticker amarillo abajo para pegarlo en el hueco brillante del código. Toca un hueco lleno para quitarlo.
          </p>
        </div>
        <div style="display:flex; gap:6px; flex-wrap:wrap;">
          ${BUILDER_PUZZLES.map((p, idx) => `
            <button class="btn-toy btn-sm ${idx === builderState.puzzleIdx ? 'btn-blue' : 'btn-white'}" onclick="initBuilder(${idx}); render();">
              Reto ${idx + 1}
            </button>
          `).join('')}
        </div>
      </div>

      <div style="margin-bottom:14px;">
        <span class="tag-badge">${esc(puzzle.character)}</span>
        <h3 style="margin:6px 0 4px;">${esc(puzzle.title)}</h3>
        <p style="margin:0; font-weight:700; color:#334155;">${esc(puzzle.story)}</p>
      </div>

      <div class="code-board">
        ${puzzle.lines.map(line => {
          if (line.slot !== undefined) {
            const pad = '&nbsp;'.repeat(line.indent || 0);
            return `<div class="code-line"><span>${pad}</span>${renderSlot(line.slot)}</div>`;
          }
          if (line.inlineSlot !== undefined) {
            return `<div class="code-line"><span>${esc(line.text || '')}</span>${renderSlot(line.inlineSlot)}<span>${esc(line.suffix || '')}</span></div>`;
          }
          return `<div class="code-line">${esc(line.text || ' ')}</div>`;
        }).join('')}
      </div>

      <p style="margin:0 0 8px; font-weight:800;">🏷️ Bandeja de Stickers (¡cuidado, hay distractores!):</p>
      <div class="sticker-tray">
        ${builderState.tray.map((st, idx) => {
          const isUsed = builderState.placed.includes(st);
          return `<button class="sticker-chip ${isUsed ? 'used' : ''}" onclick="placeSticker(builderState.tray[${idx}])">${esc(st)}</button>`;
        }).join('')}
      </div>

      <div style="display:flex; gap:10px; flex-wrap:wrap;">
        <button class="btn-toy btn-green" onclick="checkBuilder()">✅ Comprobar Código</button>
        <button class="btn-toy btn-yellow" onclick="giveBuilderHint()">💡 Pista de Quarky</button>
        <button class="btn-toy btn-white" onclick="initBuilder(${builderState.puzzleIdx}); render();">🔄 Limpiar</button>
        ${builderState.puzzleIdx < BUILDER_PUZZLES.length - 1
          ? `<button class="btn-toy btn-purple" onclick="initBuilder(${builderState.puzzleIdx + 1}); render();">Siguiente Reto ➡️</button>`
          : ''}
      </div>

      ${builderState.checked ? `
        <div class="feedback-box ${builderState.solved ? 'feedback-ok' : 'feedback-bad'}">
          ${builderState.solved
            ? `🎉 ${esc(puzzle.explanation)}`
            : `🤔 ¡Casi! Los stickers en rojo están en el lugar equivocado. Tócalos para quitarlos e intenta de nuevo (o pide una pista 💡).`}
        </div>
      ` : ''}
    </div>
  `;
}

// ============================================================================
// VIEW 4: ¡ATRAPA AL BICHO TRAMPA! (SPOT THE EXAM BUG)
// ============================================================================
function initBugHunt() {
  bugState = {
    index: 0,
    cases: shuffle(BUG_HUNT_CASES).map(c => ({ ...c, shuffledOpts: shuffle(c.options) })),
    answered: false,
    chosenIdx: null,
    score: 0
  };
}

function answerBug(optIdx) {
  if (!bugState || bugState.answered) return;
  const current = bugState.cases[bugState.index];
  bugState.answered = true;
  bugState.chosenIdx = optIdx;
  const isCorrect = current.shuffledOpts[optIdx].correct;
  if (isCorrect) {
    bugState.score++;
    state.stats.bugsSquashed++;
    playSound('good');
    addXp(20, '¡Bicho trampa aplastado!');
  } else {
    playSound('bad');
  }
  render();
}

function nextBug() {
  if (bugState.index < bugState.cases.length - 1) {
    bugState.index++;
    bugState.answered = false;
    bugState.chosenIdx = null;
  } else {
    playSound('win');
    launchConfetti(45);
    initBugHunt();
  }
  render();
}

function renderBugHunt() {
  if (!bugState) initBugHunt();
  const c = bugState.cases[bugState.index];
  const world = WORLDS.find(w => w.id === c.world);
  const progress = Math.round(((bugState.index + 1) / bugState.cases.length) * 100);

  return `
    <div class="game-panel">
      <div class="game-header">
        <div>
          <h2>🐛 ¡Atrapa al Bicho Trampa del EX378!</h2>
          <p style="margin:4px 0 0; color:var(--ink-soft); font-weight:700;">
            Cada escenario tiene una trampa real de los simulacros 1, 2 o Smart Parks. ¡Elige la cura correcta!
          </p>
        </div>
        <div style="display:flex; gap:8px; align-items:center;">
          <span class="pill">🔍 Caso ${bugState.index + 1}/${bugState.cases.length}</span>
          <span class="pill">🐞 Aplastados: ${bugState.score}</span>
        </div>
      </div>

      <div class="progress-track" style="margin-bottom:18px;">
        <div class="progress-fill" style="width:${progress}%"></div>
      </div>

      <span class="tag-badge">${world ? world.emoji + ' ' + esc(world.name) : ''}</span>
      <h3 style="margin:8px 0 6px; font-size:1.35rem;">🐛 ${esc(c.title)}</h3>
      <p style="margin:0; font-weight:700; color:#334155;">${esc(c.scenario)}</p>

      <pre class="code-snippet"><code>${esc(c.buggyCode)}</code></pre>

      <div class="options-stack">
        ${c.shuffledOpts.map((opt, idx) => {
          let cls = 'option-btn';
          if (bugState.answered) {
            if (opt.correct) cls += ' correct';
            else if (idx === bugState.chosenIdx) cls += ' wrong';
          }
          return `
            <button class="${cls}" ${bugState.answered ? 'disabled' : ''} onclick="answerBug(${idx})">
              <span>🔎</span>
              <span>${esc(opt.text)}</span>
            </button>
          `;
        }).join('')}
      </div>

      ${bugState.answered ? `
        <div class="feedback-box ${c.shuffledOpts[bugState.chosenIdx].correct ? 'feedback-ok' : 'feedback-bad'}">
          <div>${c.shuffledOpts[bugState.chosenIdx].correct ? '🎉 ' : '😅 '} ${esc(c.explanation)}</div>
          <div style="margin-top:12px;">
            <button class="btn-toy btn-blue btn-sm" onclick="nextBug()">
              ${bugState.index < bugState.cases.length - 1 ? 'Siguiente Bicho ➡️' : '🏆 ¡Nueva Ronda!'}
            </button>
          </div>
        </div>
      ` : ''}
    </div>
  `;
}

// ============================================================================
// VIEW 5: CARRERA RELÁMPAGO (SPEED QUIZ)
// ============================================================================
function startWorldQuiz(worldId) {
  selectedWorld = worldId;
  initQuiz();
  setMode('quiz', worldId);
}

function initQuiz() {
  let pool = selectedWorld === 'all'
    ? QUIZ_QUESTIONS
    : QUIZ_QUESTIONS.filter(q => q.world === selectedWorld);
  if (pool.length === 0) pool = QUIZ_QUESTIONS;

  const prepared = shuffle(pool).slice(0, 12).map(item => {
    const correctText = item.options[item.answer];
    const mixed = shuffle(item.options);
    return {
      ...item,
      mixedOptions: mixed,
      correctIdx: mixed.indexOf(correctText)
    };
  });

  quizState = {
    questions: prepared,
    idx: 0,
    hearts: 3,
    streak: 0,
    score: 0,
    answered: false,
    chosen: null,
    finished: false
  };
}

function changeQuizWorld(worldId) {
  selectedWorld = worldId;
  initQuiz();
  render();
}

function answerQuiz(optIdx) {
  if (!quizState || quizState.answered || quizState.finished) return;
  const q = quizState.questions[quizState.idx];
  quizState.answered = true;
  quizState.chosen = optIdx;

  if (optIdx === q.correctIdx) {
    quizState.streak++;
    if (quizState.streak > state.stats.bestStreak) {
      state.stats.bestStreak = quizState.streak;
    }
    const mult = quizState.streak >= 5 ? 3 : quizState.streak >= 3 ? 2 : 1;
    const pts = 15 * mult;
    quizState.score += pts;
    playSound('good');
    addXp(pts);
  } else {
    quizState.streak = 0;
    quizState.hearts--;
    playSound('bad');
    if (quizState.hearts <= 0) {
      quizState.finished = true;
    }
  }
  render();
}

function nextQuizQuestion() {
  if (quizState.idx < quizState.questions.length - 1 && quizState.hearts > 0) {
    quizState.idx++;
    quizState.answered = false;
    quizState.chosen = null;
  } else {
    quizState.finished = true;
    if (quizState.hearts > 0) {
      playSound('win');
      launchConfetti(50);
    }
  }
  render();
}

function renderQuiz() {
  if (!quizState) initQuiz();
  const pct = Math.round(((quizState.idx + (quizState.answered ? 1 : 0)) / quizState.questions.length) * 100);

  if (quizState.finished) {
    const won = quizState.hearts > 0;
    return `
      <div class="game-panel" style="text-align:center; padding:34px 20px;">
        <div style="font-size:4rem;">${won ? '🏆🚀' : '🛸💫'}</div>
        <h2>${won ? '¡Llegaste a la Meta Supersónica!' : '¡Ups! Se agotaron los corazones'}</h2>
        <p style="font-size:1.1rem; font-weight:700; color:var(--ink-soft);">
          Sumaste <strong>${quizState.score} XP</strong> en esta carrera • Mejor racha histórica: <strong>${state.stats.bestStreak} 🔥</strong>
        </p>
        <div style="display:flex; gap:12px; justify-content:center; margin-top:18px; flex-wrap:wrap;">
          <button class="btn-toy btn-green" onclick="initQuiz(); render();">🔄 Correr de Nuevo</button>
          <button class="btn-toy btn-yellow" onclick="setMode('album', selectedWorld)">📖 Repasar Cuentos</button>
        </div>
      </div>
    `;
  }

  const q = quizState.questions[quizState.idx];
  const world = WORLDS.find(w => w.id === q.world);

  return `
    <div class="game-panel">
      <div class="game-header">
        <div>
          <h2>🚀 Carrera Relámpago EX378</h2>
          <p style="margin:4px 0 0; color:var(--ink-soft); font-weight:700;">
            Encadena aciertos para activar combos x2 y x3 sin perder tus 3 corazones.
          </p>
        </div>
        <div style="display:flex; gap:8px; flex-wrap:wrap;">
          <span class="pill">${'❤️'.repeat(quizState.hearts)}${'🤍'.repeat(3 - quizState.hearts)}</span>
          <span class="pill">🔥 Racha: ${quizState.streak}</span>
          <span class="pill">⚡ ${quizState.score} XP</span>
        </div>
      </div>

      ${renderWorldFilters('changeQuizWorld')}

      <div class="rocket-bar">
        <span>🏁</span>
        <div class="rocket-track"><div class="rocket-fill" style="width:${pct}%"></div></div>
        <span>🚀 ${quizState.idx + 1}/${quizState.questions.length}</span>
      </div>

      <span class="tag-badge">${world ? world.emoji + ' ' + esc(world.name) : ''}</span>
      <h3 style="margin:10px 0 14px; font-size:1.32rem; line-height:1.4;">${esc(q.q)}</h3>

      <div class="options-stack">
        ${q.mixedOptions.map((opt, idx) => {
          let cls = 'option-btn';
          if (quizState.answered) {
            if (idx === q.correctIdx) cls += ' correct';
            else if (idx === quizState.chosen) cls += ' wrong';
          }
          const letters = ['A', 'B', 'C', 'D'];
          return `
            <button class="${cls}" ${quizState.answered ? 'disabled' : ''} onclick="answerQuiz(${idx})">
              <span class="tag-badge" style="margin:0;">${letters[idx]}</span>
              <span class="font-mono" style="font-size:0.94rem;">${esc(opt)}</span>
            </button>
          `;
        }).join('')}
      </div>

      ${quizState.answered ? `
        <div class="feedback-box ${quizState.chosen === q.correctIdx ? 'feedback-ok' : 'feedback-bad'}">
          <div>${quizState.chosen === q.correctIdx ? '🌟 ¡Exacto!' : '💡 Recuerda:'} ${esc(q.tip)}</div>
          <div style="margin-top:12px;">
            <button class="btn-toy btn-blue btn-sm" onclick="nextQuizQuestion()">
              ${quizState.idx < quizState.questions.length - 1 ? 'Siguiente Pregunta ➡️' : 'Ver Trofeo 🏆'}
            </button>
          </div>
        </div>
      ` : ''}
    </div>
  `;
}

// ============================================================================
// VIEW 6: CUENTOS Y ÁLBUM DE STICKERS
// ============================================================================
function changeAlbumWorld(worldId) {
  selectedWorld = worldId;
  render();
}

function toggleMastered(cardId) {
  const idx = state.masteredCards.indexOf(cardId);
  if (idx === -1) {
    state.masteredCards.push(cardId);
    playSound('good');
    addXp(10, '¡Tarjeta dominada!');
  } else {
    state.masteredCards.splice(idx, 1);
    playSound('pop');
    saveState();
  }
  render();
}

function resetProgress() {
  if (!confirm('¿Seguro que quieres reiniciar tus puntos XP, tarjetas dominadas y stickers?')) return;
  localStorage.removeItem(STORAGE_KEY);
  Object.assign(state, defaultState());
  saveState();
  showToast('✨ Progreso reiniciado. ¡Nueva aventura!');
  render();
}

function renderAlbum() {
  const filtered = FLASHCARDS.filter(c => {
    const matchWorld = selectedWorld === 'all' || c.world === selectedWorld;
    const q = albumSearch.trim().toLowerCase();
    const matchText = !q ||
      c.term.toLowerCase().includes(q) ||
      c.shortDesc.toLowerCase().includes(q) ||
      c.mnemonic.toLowerCase().includes(q) ||
      c.code.toLowerCase().includes(q);
    return matchWorld && matchText;
  });

  return `
    <div class="game-panel">
      <div class="game-header">
        <div>
          <h2>📖 Libro de Cuentos y Álbum de Stickers</h2>
          <p style="margin:4px 0 0; color:var(--ink-soft); font-weight:700;">
            Memoriza cada anotación y propiedad con su historia divertida y marca "Ya me lo sé ⭐" para ganar stickers.
          </p>
        </div>
        <div style="display:flex; gap:8px; flex-wrap:wrap;">
          <button class="btn-toy btn-sm ${albumTab === 'cards' ? 'btn-blue' : 'btn-white'}" onclick="albumTab='cards'; render();">📚 Tarjetas (${FLASHCARDS.length})</button>
          <button class="btn-toy btn-sm ${albumTab === 'stickers' ? 'btn-yellow' : 'btn-white'}" onclick="albumTab='stickers'; render();">🏅 Mis Stickers (${state.unlockedStickers.length}/${STICKERS.length})</button>
        </div>
      </div>

      ${albumTab === 'cards' ? `
        ${renderWorldFilters('changeAlbumWorld')}
        <div style="margin-bottom:16px;">
          <input
            type="search"
            value="${esc(albumSearch)}"
            oninput="albumSearch = this.value; render();"
            placeholder="🔍 Buscar anotación o propiedad (ej: @Blocking, smallrye, 8081, Panache...)"
            style="width:100%; padding:12px 16px; border-radius:14px; border:3px solid #CBD5E1; font-family:'Nunito',sans-serif; font-size:1rem; font-weight:700;"
          />
        </div>
        <div class="cards-grid">
          ${filtered.map(c => {
            const mastered = state.masteredCards.includes(c.id);
            const w = WORLDS.find(x => x.id === c.world);
            return `
              <article class="study-card ${mastered ? 'mastered' : ''}">
                <div style="display:flex; justify-content:space-between; align-items:center; gap:8px;">
                  <span class="tag-badge">${w ? w.emoji : ''} ${esc(c.kind)}</span>
                  <span style="font-size:0.76rem; font-weight:800; color:var(--ink-soft);">${esc(c.project)}</span>
                </div>
                <h3 class="font-mono" style="margin:2px 0; font-size:1.02rem; color:#0F172A; word-break:break-word;">${esc(c.term)}</h3>
                <div style="font-size:0.76rem; font-family:'JetBrains Mono',monospace; color:#64748B; word-break:break-word;">${esc(c.pkg)}</div>
                <p style="margin:0; font-weight:800; font-size:0.93rem;">${esc(c.shortDesc)}</p>
                <div class="mnemonic-box">${esc(c.mnemonic)}</div>
                <pre class="code-snippet" style="margin:4px 0; font-size:0.79rem;"><code>${esc(c.code)}</code></pre>
                <button class="btn-toy btn-sm ${mastered ? 'btn-green' : 'btn-white'}" style="margin-top:auto;" onclick="toggleMastered('${c.id}')">
                  ${mastered ? '⭐ ¡Ya me lo sé!' : '☆ Marcar como dominada (+10 XP)'}
                </button>
              </article>
            `;
          }).join('')}
        </div>
      ` : `
        <div class="stickers-grid">
          ${STICKERS.map(s => {
            const ok = state.unlockedStickers.includes(s.id);
            return `
              <div class="sticker-album-card ${ok ? 'unlocked' : 'locked'}">
                <div class="sticker-emoji">${s.emoji}</div>
                <h3 style="margin:4px 0;">${esc(s.name)}</h3>
                <p style="margin:0; font-size:0.86rem; font-weight:700; color:var(--ink-soft);">${esc(s.desc)}</p>
                <div style="margin-top:10px; font-size:0.82rem; font-weight:900; color:${ok ? '#16A34A' : '#64748B'};">
                  ${ok ? '✅ ¡DESBLOQUEADO!' : '🔒 Bloqueado'}
                </div>
              </div>
            `;
          }).join('')}
        </div>
        <div style="margin-top:24px; text-align:right;">
          <button class="btn-toy btn-white btn-sm" onclick="resetProgress()">🗑️ Reiniciar Progreso</button>
        </div>
      `}
    </div>
  `;
}

// ============================================================================
// VIEW 7: RADIO QUARKILANDIA (VIDEO & AUDIO PODCAST EX378)
// ============================================================================
let podcastRate = 1;
let podcastMediaType = 'video'; // 'video' | 'audio'

function getActiveMediaEl() {
  return document.getElementById(podcastMediaType === 'video' ? 'podcastVideo' : 'podcastAudio');
}

function switchPodcastMedia(type) {
  podcastMediaType = type;
  playSound('pop');
  render();
  const el = getActiveMediaEl();
  if (el) el.playbackRate = podcastRate;
}

function jumpToChapter(sec) {
  const el = getActiveMediaEl();
  if (!el) return;
  el.currentTime = sec;
  el.play().catch(() => {});
  playSound('pop');
}

function setPodcastSpeed(rate) {
  podcastRate = rate;
  const el = getActiveMediaEl();
  if (el) el.playbackRate = rate;
  document.querySelectorAll('.speed-btn').forEach(btn => {
    btn.classList.toggle('btn-yellow', parseFloat(btn.dataset.rate) === rate);
    btn.classList.toggle('btn-white', parseFloat(btn.dataset.rate) !== rate);
  });
}

function renderPodcast() {
  const ep = PODCAST_EPISODE;
  return `
    <div class="game-panel">
      <div class="game-header">
        <div>
          <h2>🎙️ Radio Quarkilandia — Video & Audio Podcast EX378</h2>
          <p style="margin:4px 0 0; color:var(--ink-soft); font-weight:700;">
            Míralo en Video HD (renderizado con HyperFrames) o escúchalo en modo solo audio.
          </p>
        </div>
        <div style="display:flex; gap:8px; flex-wrap:wrap;">
          <a class="btn-toy btn-purple btn-sm" href="${esc(ep.videoSrc)}" download="${esc(ep.videoDownloadName)}" style="text-decoration:none;">
            ⬇️ Video MP4
          </a>
          <a class="btn-toy btn-green btn-sm" href="${esc(ep.audioSrc)}" download="${esc(ep.downloadName)}" style="text-decoration:none;">
            ⬇️ Audio MP3
          </a>
        </div>
      </div>

      <div style="display:flex; gap:8px; margin-bottom:14px; flex-wrap:wrap;">
        <button class="btn-toy btn-sm ${podcastMediaType === 'video' ? 'btn-blue' : 'btn-white'}" onclick="switchPodcastMedia('video')">🎬 Modo Video HD (HyperFrames)</button>
        <button class="btn-toy btn-sm ${podcastMediaType === 'audio' ? 'btn-blue' : 'btn-white'}" onclick="switchPodcastMedia('audio')">🎧 Modo Solo Audio (MP3)</button>
      </div>

      <div class="podcast-player-card">
        <div style="display:flex; align-items:center; gap:16px; flex-wrap:wrap; margin-bottom:14px;">
          <div class="podcast-cover">${podcastMediaType === 'video' ? '🎬' : '🎙️'}</div>
          <div style="flex:1; min-width:220px;">
            <span class="tag-badge">${podcastMediaType === 'video' ? '🎬 Video Podcast 720p HD' : '🎧 Audio Podcast MP3'} • ${esc(ep.durationLabel)}</span>
            <h3 style="margin:6px 0 4px; font-size:1.35rem;">${esc(ep.title)}</h3>
            <p style="margin:0; font-weight:700; color:var(--ink-soft);">Locutores: ${esc(ep.hosts)}</p>
          </div>
        </div>

        ${podcastMediaType === 'video' ? `
          <video id="podcastVideo" controls preload="metadata" style="width:100%; border-radius:16px; border:3px solid #334155; background:#0F172A; margin-bottom:14px;">
            <source src="${esc(ep.videoSrc)}" type="video/mp4" />
            Tu navegador no soporta video HTML5.
          </video>
        ` : `
          <audio id="podcastAudio" controls preload="metadata" style="width:100%; border-radius:14px; margin-bottom:14px;">
            <source src="${esc(ep.audioSrc)}" type="audio/mpeg" />
            Tu navegador no soporta audio HTML5.
          </audio>
        `}

        <div style="display:flex; align-items:center; gap:8px; flex-wrap:wrap;">
          <span style="font-weight:800; font-size:0.9rem;">⚡ Velocidad:</span>
          ${[1, 1.25, 1.5, 1.75].map(r => `
            <button class="btn-toy btn-sm speed-btn ${podcastRate === r ? 'btn-yellow' : 'btn-white'}" data-rate="${r}" onclick="setPodcastSpeed(${r})">${r}x</button>
          `).join('')}
        </div>
      </div>

      <h3 style="margin:20px 0 12px; font-size:1.25rem;">📑 Capítulos (haz clic para saltar al tema)</h3>
      <div class="chapters-list">
        ${ep.chapters.map(ch => `
          <button class="chapter-btn" onclick="jumpToChapter(${ch.startSec})">
            <span class="chapter-emoji">${ch.emoji}</span>
            <span class="chapter-title">${esc(ch.title)}</span>
            <span class="chapter-time">▶️ ${esc(ch.label)}</span>
          </button>
        `).join('')}
      </div>
    </div>
  `;
}

// ---------- MAIN RENDER & INIT ----------
function render() {
  const root = document.getElementById('appRoot');
  if (activeMode === 'home') root.innerHTML = renderHome();
  else if (activeMode === 'memory') root.innerHTML = renderMemory();
  else if (activeMode === 'builder') root.innerHTML = renderBuilder();
  else if (activeMode === 'bughunt') root.innerHTML = renderBugHunt();
  else if (activeMode === 'quiz') root.innerHTML = renderQuiz();
  else if (activeMode === 'album') root.innerHTML = renderAlbum();
  else if (activeMode === 'podcast') root.innerHTML = renderPodcast();
}

document.addEventListener('DOMContentLoaded', () => {
  document.querySelectorAll('.mode-tab').forEach(btn => {
    btn.addEventListener('click', () => {
      playSound('pop');
      setMode(btn.dataset.mode);
    });
  });

  document.getElementById('brandHomeBtn').addEventListener('click', () => {
    playSound('pop');
    setMode('home');
  });

  document.getElementById('soundToggleBtn').addEventListener('click', () => {
    state.sound = !state.sound;
    saveState();
    if (state.sound) playSound('good');
  });

  updateHud();
  render();
});
