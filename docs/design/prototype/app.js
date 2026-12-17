const state = {
  screen: 'dashboard',
  theme: 'dark',
  offline: true,
  xp: 420,
  streak: 5,
  code: `def inverser_chaine(texte):\n    return texte[::-1]\n\nprint(inverser_chaine("PyMobile"))`,
  consoleOutput: {
    status: 'idle',
    title: 'Console Chaquopy (prête)',
    body: 'Appuyez sur "Exécuter ▶" ou "Valider ✓" pour tester votre fonction.'
  },
  quizSelected: null
};

const MODULES = [
  { id: 'm1', title: '1. Variables & Types', done: 4, total: 4, status: 'Terminé' },
  { id: 'm2', title: '2. Structures de Contrôle', done: 2, total: 4, status: 'En cours' },
  { id: 'm3', title: '3. Fonctions & Portée', done: 1, total: 3, status: 'Débloqué' },
  { id: 'm4', title: '4. POO en Python', done: 0, total: 4, status: 'Verrouillé' },
  { id: 'm5', title: '5. Manipulation de Données', done: 0, total: 4, status: 'Verrouillé' }
];

const screenContainer = document.getElementById('screenContainer');
const bottomNav = document.getElementById('bottomNav');

function render() {
  document.querySelectorAll('.nav-item').forEach(btn => {
    const tab = btn.dataset.tab;
    const activeTab = (state.screen === 'lesson' || state.screen === 'quiz') ? 'courses' : state.screen;
    btn.classList.toggle('active', tab === activeTab);
  });

  if (state.screen === 'dashboard') renderDashboard();
  else if (state.screen === 'courses') renderCourses();
  else if (state.screen === 'lesson') renderLesson();
  else if (state.screen === 'editor') renderEditor();
  else if (state.screen === 'quiz') renderQuiz();
  else if (state.screen === 'profile') renderProfile();
}

function renderDashboard() {
  screenContainer.innerHTML = `
    <div class="top-header">
      <div>
        <div style="font-size:12px;color:var(--text-muted)">Bon retour,</div>
        <div class="screen-title">Étudiant GI3</div>
      </div>
      <span class="offline-chip">${state.offline ? '● Hors-ligne prêt' : '☁️ Sync actif'}</span>
    </div>

    <div class="card hero-stats">
      <div class="progress-ring">
        <div class="progress-ring-inner">42%<span>Parcours</span></div>
      </div>
      <div class="stat-pills">
        <div class="stat-pill">🔥 ${state.streak} jours de suite</div>
        <div class="stat-pill">⭐ ${state.xp} XP gagnés</div>
        <div class="stat-pill">🏅 2 / 6 Badges</div>
      </div>
    </div>

    <div class="card">
      <div style="font-size:11px;font-weight:700;color:var(--primary);text-transform:uppercase;">Reprendre le cours</div>
      <div style="font-weight:700;font-size:15px;margin:4px 0;">Module 3 · Créer et appeler une fonction</div>
      <div style="font-size:12px;color:var(--text-muted);margin-bottom:12px;">Défi : Inverser une chaîne sans reversed()</div>
      <button class="btn-primary" onclick="navigate('editor')">Continuer le défi ▶</button>
    </div>

    <div class="card">
      <div style="font-weight:700;font-size:14px;margin-bottom:8px;">Accès rapide</div>
      <div style="display:grid;grid-template-columns:1fr 1fr;gap:8px;">
        <button class="btn-secondary" onclick="navigate('lesson')">📖 Lire la leçon</button>
        <button class="btn-secondary" onclick="navigate('quiz')">✅ QCM Chapitre</button>
      </div>
    </div>
  `;
}

function renderCourses() {
  screenContainer.innerHTML = `
    <div class="top-header">
      <div class="screen-title">Parcours Python</div>
      <span class="badge-tag">5 Modules</span>
    </div>
    ${MODULES.map(m => {
      const pct = Math.round((m.done / m.total) * 100);
      const locked = m.status === 'Verrouillé';
      return `
        <div class="card module-card" style="opacity:${locked ? 0.6 : 1}" onclick="${locked ? '' : "navigate('lesson')"}">
          <div class="module-head">
            <strong style="font-size:14px;">${m.title}</strong>
            <span class="badge-tag">${locked ? '🔒 ' : ''}${m.status}</span>
          </div>
          <div style="font-size:12px;color:var(--text-muted);">${m.done}/${m.total} chapitres validés</div>
          <div class="progress-bar-track">
            <div class="progress-bar-fill" style="width:${pct}%"></div>
          </div>
        </div>
      `;
    }).join('')}
  `;
}

function renderLesson() {
  screenContainer.innerHTML = `
    <div class="top-header">
      <button class="btn-secondary" onclick="navigate('courses')">← Modules</button>
      <span class="badge-tag">Leçon · 15 min</span>
    </div>
    <div class="card">
      <h2 style="font-size:17px;margin-bottom:8px;">Les Fonctions & Slicing en Python</h2>
      <p style="font-size:13px;line-height:1.55;color:var(--text-muted);margin-bottom:10px;">
        En Python, une fonction se déclare avec le mot-clé <code>def</code> suivi de deux-points <code>:</code> et d'un bloc indenté de <strong>4 espaces</strong>.
      </p>
      <div class="code-block-static">def saluer(nom):
    return f"Bonjour {nom}!"

print(saluer("ENSA"))</div>
      <div style="display:flex;gap:8px;margin-top:12px;">
        <button class="btn-secondary" style="flex:1" onclick="loadExampleAndOpen()">Essayer dans l'éditeur</button>
        <button class="btn-primary" style="flex:1" onclick="navigate('editor')">Défi de Code →</button>
      </div>
    </div>
    <div class="card" style="border-left:4px solid var(--secondary);">
      <strong style="font-size:13px;">💡 Astuce Python</strong>
      <p style="font-size:12px;color:var(--text-muted);margin-top:4px;">
        Le découpage (<em>slicing</em>) <code>texte[::-1]</code> parcourt une chaîne de la fin vers le début avec un pas de -1.
      </p>
    </div>
  `;
}

function renderEditor() {
  const lines = state.code.split('\n').length;
  const lineNumbersHtml = Array.from({ length: Math.max(lines, 6) }, (_, i) => i + 1).join('<br>');
  const cls = state.consoleOutput.status === 'ok'
    ? 'console-ok'
    : state.consoleOutput.status === 'err'
      ? 'console-err'
      : state.consoleOutput.status === 'warn'
        ? 'console-warn'
        : '';

  screenContainer.innerHTML = `
    <div class="top-header">
      <div class="screen-title" style="font-size:16px;">Défi : Inverser une chaîne</div>
      <span class="badge-tag">+60 XP</span>
    </div>

    <div class="card" style="padding:10px 12px;font-size:12px;color:var(--text-muted);">
      Écrire <code>inverser_chaine(texte)</code> qui retourne <code>texte</code> inversée.
      <span style="color:var(--primary);cursor:pointer;font-weight:600;" onclick="alert('Indice : utilisez texte[::-1]')">[Indice]</span>
    </div>

    <div class="editor-wrapper">
      <div class="editor-body">
        <div id="lineNumbers" class="line-numbers">${lineNumbersHtml}</div>
        <textarea id="codeInput" class="code-textarea" spellcheck="false">${state.code}</textarea>
      </div>
      <div class="shortcut-bar">
        ${['Tab', ':', '(', ')', '=', '"', "'", '[', ']', '_'].map(sym =>
          `<button class="key-btn" data-sym="${sym === '"' ? '&quot;' : sym}">${sym}</button>`
        ).join('')}
      </div>
    </div>

    <div class="editor-actions">
      <button class="btn-secondary" id="runBtn">▶ Exécuter</button>
      <button class="btn-primary" id="validateBtn">✓ Valider le défi</button>
    </div>

    <div class="console-box ${cls}">
      <div style="font-weight:700;margin-bottom:4px;">${state.consoleOutput.title}</div>
      <div style="white-space:pre-wrap;">${state.consoleOutput.body}</div>
    </div>
  `;

  const codeInput = document.getElementById('codeInput');
  const lineNumbers = document.getElementById('lineNumbers');

  codeInput.addEventListener('input', () => {
    state.code = codeInput.value;
    const count = state.code.split('\n').length;
    lineNumbers.innerHTML = Array.from({ length: Math.max(count, 6) }, (_, i) => i + 1).join('<br>');
  });

  // Auto-indentation après ':'
  codeInput.addEventListener('keydown', (e) => {
    if (e.key === 'Enter') {
      const pos = codeInput.selectionStart;
      const before = codeInput.value.slice(0, pos);
      const currentLine = before.split('\n').pop();
      const indentMatch = currentLine.match(/^\s*/);
      let indent = indentMatch ? indentMatch[0] : '';
      if (currentLine.trim().endsWith(':')) indent += '    ';
      if (indent.length > 0) {
        e.preventDefault();
        const after = codeInput.value.slice(pos);
        codeInput.value = before + '\n' + indent + after;
        codeInput.selectionStart = codeInput.selectionEnd = pos + 1 + indent.length;
        state.code = codeInput.value;
        codeInput.dispatchEvent(new Event('input'));
      }
    }
  });

  document.querySelectorAll('.key-btn').forEach(btn => {
    btn.addEventListener('click', () => {
      const sym = btn.textContent === 'Tab' ? '    ' : btn.textContent;
      const start = codeInput.selectionStart;
      const end = codeInput.selectionEnd;
      codeInput.value = codeInput.value.slice(0, start) + sym + codeInput.value.slice(end);
      codeInput.focus();
      codeInput.selectionStart = codeInput.selectionEnd = start + sym.length;
      state.code = codeInput.value;
      codeInput.dispatchEvent(new Event('input'));
    });
  });

  document.getElementById('runBtn').addEventListener('click', simulateRun);
  document.getElementById('validateBtn').addEventListener('click', simulateValidate);
}

function simulateRun() {
  const code = state.code;
  if (code.includes('while True')) {
    state.consoleOutput = {
      status: 'warn',
      title: '⏱️ Timeout (3000 ms) — Boucle infinie stoppée',
      body: 'sys.settrace a interrompu l\'exécution pour protéger le téléphone. Vérifiez la condition de sortie de votre boucle.'
    };
  } else if (!code.includes('def inverser_chaine') && code.includes('def ')) {
    state.consoleOutput = {
      status: 'err',
      title: '❌ NameError (traduit)',
      body: 'La fonction attendue doit se nommer exactement `inverser_chaine`.'
    };
  } else if (/^\s*def\s+[^\n]+[^:]\s*$/m.test(code)) {
    state.consoleOutput = {
      status: 'err',
      title: '❌ SyntaxError ligne 1 (traduit)',
      body: 'Erreur de syntaxe : il manque les deux-points `:` à la fin de la déclaration `def`.'
    };
  } else {
    state.consoleOutput = {
      status: 'ok',
      title: '✅ Sortie stdout (Chaquopy · 42 ms)',
      body: 'eliboMyP'
    };
  }
  render();
}

function simulateValidate() {
  const code = state.code;
  const looksValid = code.includes('def inverser_chaine') && (code.includes('[::-1]') || code.includes('for '));
  if (looksValid && !code.includes('while True')) {
    state.xp += 60;
    state.consoleOutput = {
      status: 'ok',
      title: '🎉 3/3 Tests réussis (+60 XP) !',
      body: '✓ Test 1 (visible) : "python" -> "nohtyp"\n✓ Test 2 (caché) : "" -> ""\n✓ Test 3 (caché) : "ENSA" -> "ASNE"\n\nChapitre suivant débloqué !'
    };
  } else {
    state.consoleOutput = {
      status: 'err',
      title: '❌ 1/3 Tests réussis',
      body: '✗ Test 1 (visible) : inverser_chaine("python") n\'a pas retourné "nohtyp".\nAstuce : vérifiez l\'instruction `return`.'
    };
  }
  render();
}

function renderQuiz() {
  const options = [
    'A. "nohtyp"',
    'B. "python"',
    'C. "p"',
    'D. Une erreur IndexError'
  ];
  screenContainer.innerHTML = `
    <div class="top-header">
      <button class="btn-secondary" onclick="navigate('courses')">← Retour</button>
      <span class="badge-tag">QCM · Question 1/5</span>
    </div>
    <div class="card">
      <div style="font-weight:700;font-size:15px;margin-bottom:10px;">
        Que retourne l'expression Python suivante ?
      </div>
      <div class="code-block-static" style="margin-bottom:12px;">mot = "python"
print(mot[::-1])</div>
      ${options.map((opt, idx) => {
        let cls = '';
        if (state.quizSelected !== null) {
          if (idx === 0) cls = 'correct';
          else if (idx === state.quizSelected) cls = 'wrong';
        }
        return `<button class="quiz-option ${cls}" onclick="selectQuiz(${idx})">${opt}</button>`;
      }).join('')}
      ${state.quizSelected !== null ? `
        <div style="font-size:12px;color:var(--success);margin-top:8px;">
          ✓ Explication : un pas de -1 lit la chaîne de droite à gauche.
        </div>
      ` : ''}
    </div>
  `;
}

function renderProfile() {
  screenContainer.innerHTML = `
    <div class="top-header">
      <div class="screen-title">Profil & Badges</div>
      <span class="badge-tag">DataStore</span>
    </div>
    <div class="card" style="display:flex;justify-content:space-between;align-items:center;">
      <div>
        <div style="font-weight:800;font-size:16px;">Étudiant ENSA Khouribga</div>
        <div style="font-size:12px;color:var(--text-muted);">Record streak : 7 jours · ${state.xp} XP</div>
      </div>
      <span style="font-size:28px;">🐍</span>
    </div>
    <div style="font-weight:700;font-size:14px;">Badges de compétences</div>
    <div class="badges-grid">
      <div class="badge-card"><div style="font-size:24px;">💻</div><strong style="font-size:12px;">Hello Python!</strong></div>
      <div class="badge-card"><div style="font-size:24px;">🔥</div><strong style="font-size:12px;">Série 5 jours</strong></div>
      <div class="badge-card locked"><div style="font-size:24px;">⚙️</div><strong style="font-size:12px;">Architecte Fonctions</strong></div>
      <div class="badge-card locked"><div style="font-size:24px;">🧱</div><strong style="font-size:12px;">Maître POO</strong></div>
    </div>
    <div class="card">
      <div style="font-weight:700;font-size:13px;margin-bottom:8px;">Préférences locales (DataStore)</div>
      <div class="control-row"><span>Mode Sombre Material 3</span><button class="btn-secondary" onclick="toggleTheme()">Basculer</button></div>
      <div class="control-row"><span>Auto-indentation (4 espaces)</span><span style="color:var(--success);font-weight:700;">Activée</span></div>
    </div>
  `;
}

window.navigate = (screen) => { state.screen = screen; render(); };
window.loadExampleAndOpen = () => {
  state.code = `def saluer(nom):\n    return f"Bonjour {nom}!"\n\nprint(saluer("ENSA"))`;
  state.screen = 'editor';
  render();
};
window.selectQuiz = (idx) => { state.quizSelected = idx; render(); };
window.toggleTheme = toggleTheme;

function toggleTheme() {
  state.theme = state.theme === 'dark' ? 'light' : 'dark';
  document.documentElement.setAttribute('data-theme', state.theme);
  document.getElementById('themeToggle').textContent = state.theme === 'dark' ? '🌙 Mode Sombre' : '☀️ Mode Clair';
}

document.getElementById('themeToggle').addEventListener('click', toggleTheme);
document.getElementById('offlineToggle').addEventListener('click', (e) => {
  state.offline = !state.offline;
  e.target.textContent = state.offline ? '✈️ Hors-ligne (Offline-First)' : '📶 En ligne (Cloud Sync)';
  document.getElementById('statusIcons').textContent = `${state.offline ? '✈️' : '📶'} 🔋 94%`;
  render();
});

bottomNav.querySelectorAll('.nav-item').forEach(btn => {
  btn.addEventListener('click', () => navigate(btn.dataset.tab));
});

document.querySelectorAll('.link-btn').forEach(btn => {
  btn.addEventListener('click', () => navigate(btn.dataset.nav));
});

render();
