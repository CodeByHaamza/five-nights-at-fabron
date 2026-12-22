// Raccourcis d'affichage partagés par tous les modules.

export const $ = (id) => document.getElementById(id);

export const setHidden = (element, hidden) => element.classList.toggle('hidden', hidden);

const SCREENS = ['title-screen', 'intro-screen', 'game-screen', 'game-over-screen', 'victory-screen'];

/** Affiche un écran et masque tous les autres. */
export function showScreen(id) {
    SCREENS.forEach((screen) => setHidden($(screen), screen !== id));
    setHidden($('camera-system'), true);
    setHidden($('camera-effects'), id !== 'title-screen');
    setHidden($('temperature-ui'), id !== 'game-screen');
}

export const wait = (ms) => new Promise((resolve) => { setTimeout(resolve, ms); });
