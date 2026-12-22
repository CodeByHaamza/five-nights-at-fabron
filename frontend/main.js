// Point d'entrée : relie le menu, la nuit et les outils de développement.

import { logout } from './js/api.js';
import { isMuted, toggleMute } from './js/audio.js';
import { onPositions, setUpDevTools } from './js/dev.js';
import { askLogin, setUpMenu, showMenu } from './js/menu.js';
import { setUpNight, startNight } from './js/night.js';
import { $, showScreen } from './js/screens.js';

const INTRO_DURATION = 20_000;
let starting = false;

async function play() {
    if (starting) return; // Un double clic ne lance qu'une nuit
    starting = true;
    try {
        await startNight({ intro: showIntro });
    } catch (error) {
        returnToMenu(error);
    } finally {
        starting = false;
    }
}

/** La coupure de presse de la première nuit, que l'on peut passer. */
function showIntro() {
    showScreen('intro-screen');
    return new Promise((resolve) => {
        const timer = setTimeout(resolve, INTRO_DURATION);
        $('btn-skip-intro').addEventListener('click', () => { clearTimeout(timer); resolve(); }, { once: true });
    });
}

function returnToMenu(error) {
    if (error?.status === 401) logout();
    showMenu();
    if (error?.status === 401) askLogin('Votre session a expiré, reconnectez-vous.');
    else if (error && !error.status) askLogin('Le serveur ne répond pas.');
}

function showMute() {
    const muted = isMuted();
    $('btn-mute').textContent = muted ? '🔇' : '🔊';
    $('btn-mute').setAttribute('aria-pressed', String(muted));
}

$('btn-mute').addEventListener('click', () => { toggleMute(); showMute(); });

setUpMenu(play);
setUpNight({ onReturnToMenu: returnToMenu, onPositions });
setUpDevTools(play);
showMute();
showMenu();
