// Écran titre : connexion, progression du joueur, classement et consignes.

import { api, authenticate, currentPlayer, logout } from './api.js';
import { showDevTools } from './dev.js';
import { $, setHidden, showScreen } from './screens.js';

const MODALS = ['auth-modal', 'leaderboard-modal', 'rules-modal'];

export function setUpMenu(play) {
    $('btn-show-login').addEventListener('click', () => askLogin());
    $('btn-leaderboard').addEventListener('click', showLeaderboard);
    $('btn-rules').addEventListener('click', () => openModal('rules-modal'));
    $('btn-new-game').addEventListener('click', play);
    $('btn-logout').addEventListener('click', () => { logout(); showMenu(); });
    $('auth-form').addEventListener('submit', submitLogin);
    document.querySelectorAll('.close-btn').forEach((button) => button.addEventListener('click', closeModals));
    document.addEventListener('keydown', (event) => { if (event.key === 'Escape') closeModals(); });
}

export function showMenu() {
    showScreen('title-screen');
    const player = currentPlayer();
    setHidden($('btn-show-login'), Boolean(player));
    setHidden($('btn-new-game'), !player);
    setHidden($('player-stats-container'), !player);
    showDevTools();
    if (!player) return;

    $('player-name-display').textContent = player.username;
    $('max-night-display').textContent = player.maxNight;
    $('best-score-display').textContent = player.bestScore;
    const started = player.currentNight > 1;
    $('btn-new-game-text').textContent = started ? 'Continue' : 'New Game';
    $('btn-new-game-sub').textContent = started ? `Night ${player.currentNight}` : '';
}

const closeModals = () => MODALS.forEach((id) => setHidden($(id), true));

function openModal(id) {
    closeModals();
    setHidden($(id), false);
}

export function askLogin(message = '') {
    openModal('auth-modal');
    $('auth-message').textContent = message;
    $('auth-username').focus();
}

async function submitLogin(event) {
    event.preventDefault();
    const password = $('auth-password');
    try {
        await authenticate(event.submitter?.value ?? 'login', $('auth-username').value.trim(), password.value);
        password.value = '';
        closeModals();
        showMenu();
    } catch (error) {
        $('auth-message').textContent = error.status ? error.message : 'Le serveur ne répond pas.';
    }
}

async function showLeaderboard() {
    openModal('leaderboard-modal');
    showMessage('Connexion au réseau du Crous...');
    try {
        const players = await api('/leaderboard');
        if (players.length === 0) showMessage('Aucun score enregistré. Soyez le premier !');
        else $('score-body').replaceChildren(...players.map(scoreRow));
    } catch {
        showMessage('Erreur de connexion au serveur.');
    }
}

// textContent et non innerHTML : un pseudo n'est jamais interprété comme du HTML.
function row(...cells) {
    const line = document.createElement('tr');
    line.append(...cells.map((text) => Object.assign(document.createElement('td'), { textContent: text })));
    return line;
}

const scoreRow = ({ playerName, scoreValue, maxNight }, index) => row(`#${index + 1}`, playerName, maxNight, scoreValue);

function showMessage(text) {
    const line = row(text);
    line.firstChild.colSpan = 4;
    $('score-body').replaceChildren(line);
}
