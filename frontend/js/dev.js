// Outils de développement. Le serveur ne les accepte que pour les comptes listés dans DEV_PLAYERS.

import { api, currentPlayer, updatePlayer } from './api.js';
import { crashWithGoldenFabron, leaveNight, refresh, setGoldenFabron } from './night.js';
import { $, setHidden, showScreen } from './screens.js';

const FIRST_STEPS = ['ext_03', 'ext_01_0'];
const LAST_STEPS = ['porte_droite', 'porte_gauche', 'ext_01_3'];

const select = $('dev-animatronic-select');
let positions = {};

export function setUpDevTools(play) {
    $('dev-toggle').addEventListener('click', () => {
        $('dev-arrow').textContent = $('dev-body').classList.toggle('hidden') ? '▶' : '▼';
    });
    select.addEventListener('change', updateButtons);
    $('btn-dev-forward').addEventListener('click', () => move(true));
    $('btn-dev-backward').addEventListener('click', () => move(false));
    $('btn-dev-jumpscare').addEventListener('click', attack);
    $('btn-dev-give-up').addEventListener('click', giveUp);
    $('btn-dev-set-night').addEventListener('click', async () => {
        const { night } = await api('/game/dev/set-night', { night: Number($('dev-night-input').value) || 1 });
        updatePlayer({ currentNight: night });
        play();
    });
}

export function showDevTools() {
    const allowed = Boolean(currentPlayer()?.dev);
    setHidden($('dev-panel'), !allowed);
    setHidden($('dev-panel-title'), !allowed);
}

export function onPositions(newPositions) {
    positions = newPositions;
    updateButtons();
}

function updateButtons() {
    const golden = select.value === 'GoldenFabron';
    $('btn-dev-backward').disabled = !golden && FIRST_STEPS.includes(positions[select.value]);
    $('btn-dev-forward').disabled = !golden && LAST_STEPS.includes(positions[select.value]);
}

async function move(forward) {
    if (select.value === 'GoldenFabron') return setGoldenFabron(forward);
    await api('/game/dev/move', { animatronic: select.value, forward });
    return refresh();
}

async function attack() {
    if (select.value === 'GoldenFabron') return crashWithGoldenFabron();
    await api('/game/dev/jumpscare', { animatronic: select.value });
    return refresh();
}

async function giveUp() {
    updatePlayer(await api('/game/gameover', {}));
    leaveNight();
    showScreen('game-over-screen');
}
