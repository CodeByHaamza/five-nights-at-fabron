// Le déroulé d'une nuit. Le serveur simule tout (monstres, température, heure) : ce module lui envoie
// les gestes du joueur et montre ce qu'il répond.

import { api, updatePlayer } from './api.js';
import { musicBox, phone, playSound, serverAmbience, stop } from './audio.js';
import {
    CAMERAS, SPAWN_POSITIONS, cameraImage, jumpscareImage, jumpscareSound, officeImage, officeScene, windowImage,
} from './scenes.js';
import { $, setHidden, showScreen, wait } from './screens.js';

const SYNC_INTERVAL = 1_000;
const GOLDEN_FIRST_NIGHT = 4;
const GOLDEN_SIGHTING_CHANCE = 1 / 25;
const GOLDEN_CRASH_CHANCE = 1 / 50;

const ui = {
    view: $('main-view-img'),
    feed: $('cam-feed-img'),
    cameras: $('camera-system'),
    openServer: $('btn-open-server'),
    windowButton: $('btn-window'),
    cameraButtons: [...document.querySelectorAll('.cam-btn')],
};

let night = null;             // La nuit en cours, ou null au menu
let onReturnToMenu = () => {};
let onPositions = () => {};

function newNight(level) {
    return {
        level,
        leftDoorClosed: false,
        rightDoorClosed: false,
        windowClosed: false,
        serverDoorOpen: true,
        openingServerDoor: false, // Ouverture demandée, pas encore confirmée par le serveur
        blackout: false,
        goldenFabron: false,
        positions: { ...SPAWN_POSITIONS },
        heardAtDoor: new Set(),   // Monstres dont l'arrivée à la porte a déjà été signalée
        place: 'desk',            // desk, window ou cameras
        camera: 'int_01',
        syncing: false,
        syncAgain: false,
        timers: [],
    };
}

/** Relie les commandes de l'écran de jeu. */
export function setUpNight(callbacks) {
    ({ onReturnToMenu, onPositions } = callbacks);
    $('door-left-zone').addEventListener('click', () => toggleDoor('left'));
    $('door-right-zone').addEventListener('click', () => toggleDoor('right'));
    $('window-zone').addEventListener('click', toggleWindow);
    ui.windowButton.addEventListener('click', () => goTo(night.place === 'window' ? 'desk' : 'window'));
    $('btn-camera').addEventListener('click', () => goTo('cameras'));
    $('btn-close-camera').addEventListener('click', () => goTo('desk'));
    ui.openServer.addEventListener('click', openServerDoor);
    ui.cameraButtons.forEach((button) => button.addEventListener('click', () => watch(button.dataset.cam)));
    phone.button.addEventListener('click', () => phone.toggle());
    $('btn-return-menu-go').addEventListener('click', () => onReturnToMenu());
    document.addEventListener('keydown', onKey);
}

export async function startNight({ intro }) {
    const { night: level, resumed } = await api('/game/start', {});
    if (level === 1 && !resumed) await intro();

    night = newNight(level);
    $('in-game-night').textContent = level;
    $('in-game-hour').textContent = '12';
    showTemperature(0);
    showScreen('game-screen');
    goTo('desk');
    serverAmbience.start();
    if (!resumed) phone.schedule(level);
    if (resumed) await recoverDoors();
    sync();
    if (night) night.timers.push(setInterval(sync, SYNC_INTERVAL));
}

/** Après un rechargement de la page, retrouve les portes telles qu'elles étaient. */
async function recoverDoors() {
    const state = await api('/game/state', {});
    const { leftDoorClosed, rightDoorClosed, windowClosed } = state;
    Object.assign(night, { leftDoorClosed, rightDoorClosed, windowClosed });
    receive(state);
}

// --- Gestes du joueur ---------------------------------------------------------------------------

const canAct = (place) => night && !night.blackout && night.place === place;

function toggleDoor(side) {
    if (!canAct('desk')) return;
    const door = `${side}DoorClosed`;
    night[door] = !night[door];
    playSound(night[door] ? 'sfx_door_slam.mp3' : 'sfx_door_open.mp3');
    render();
    sync();
}

function toggleWindow() {
    if (!canAct('window')) return;
    night.windowClosed = !night.windowClosed;
    playSound(night.windowClosed ? 'sfx_window_close.mp3' : 'sfx_window_open.mp3');
    render();
    sync();
}

function goTo(place) {
    if (!night || night.blackout) return;
    const leavingCameras = night.place === 'cameras' && place !== 'cameras';
    night.place = place;
    setHidden(ui.cameras, place !== 'cameras');
    setHidden($('camera-effects'), place !== 'cameras');
    setHidden($('office-controls'), place === 'cameras');
    setHidden($('btn-camera'), place !== 'desk');
    setHidden($('door-left-zone'), place !== 'desk');
    setHidden($('door-right-zone'), place !== 'desk');
    setHidden($('window-zone'), place !== 'window');
    ui.windowButton.textContent = place === 'window' ? 'Bureau' : 'Fenêtre';
    if (place === 'cameras') flashCamera();
    render();

    if (leavingCameras && night.goldenFabron) {
        night.goldenFabron = false;
        if (Math.random() < GOLDEN_CRASH_CHANCE) crashWithGoldenFabron();
    }
}

function watch(camera) {
    if (!canAct('cameras') || camera === night.camera) return;
    night.camera = camera;
    flashCamera();
    render();
}

/** Parasites affichés un bref instant au changement de caméra. */
function flashCamera() {
    setHidden($('cam-transition'), false);
    setTimeout(() => setHidden($('cam-transition'), true), 150);
}

function openServerDoor() {
    if (!canAct('cameras') || night.serverDoorOpen) return;
    night.serverDoorOpen = true;
    night.openingServerDoor = true;
    playSound('sfx_door_open.mp3');
    serverAmbience.start();
    if (night.level >= GOLDEN_FIRST_NIGHT && Math.random() < GOLDEN_SIGHTING_CHANCE) night.goldenFabron = true;
    render();
    sync();
}

// Touches désignées par leur emplacement : A et D sont les touches Q et D d'un clavier français.
const KEYS = {
    KeyA: () => toggleDoor('left'),
    KeyD: () => toggleDoor('right'),
    KeyF: () => night.place !== 'cameras' && goTo(night.place === 'window' ? 'desk' : 'window'),
    Space: () => (night.place === 'window' ? toggleWindow() : goTo(night.place === 'cameras' ? 'desk' : 'cameras')),
    ArrowLeft: () => cycleCamera(-1),
    ArrowRight: () => cycleCamera(1),
    KeyE: () => night.camera === 'int_01' && openServerDoor(),
};

function onKey(event) {
    if (!night || event.repeat || event.ctrlKey || event.metaKey || event.altKey || !KEYS[event.code]) return;
    if (event.target.matches('input, select')) return;
    event.preventDefault();
    KEYS[event.code]();
}

const cycleCamera = (step) => night.place === 'cameras'
    && watch(CAMERAS.at((CAMERAS.indexOf(night.camera) + step) % CAMERAS.length));

// --- Affichage ----------------------------------------------------------------------------------

/** N'assigne src que si l'image change, pour ne pas la recharger chaque seconde. */
function setImage(element, src) {
    if (element.getAttribute('src') !== src) element.src = src;
}

function render() {
    if (night.blackout) return;
    if (night.place === 'cameras') {
        setImage(ui.feed, cameraImage(night.camera, night));
        ui.cameraButtons.forEach((button) => button.classList.toggle('active', button.dataset.cam === night.camera));
        setHidden(ui.openServer, night.camera !== 'int_01');
        ui.openServer.classList.toggle('disabled', night.serverDoorOpen);
    } else {
        setImage(ui.view, night.place === 'window' ? windowImage(night.windowClosed) : officeImage(night));
    }
    musicBox.setPlaying(night.place === 'cameras' && night.camera === 'int_04' && night.positions.Oneeyed === 'int_04');
    if (night.place === 'desk') announceVisitors();
}

const DOORS = { Bluebear: 'right', Oneeyed: 'right', Redbear: 'left' };
const doorRoom = (name) => (DOORS[name] === 'left' ? 'porte_gauche' : 'porte_droite');

/** Signale une seule fois un monstre arrivé devant une porte ouverte. */
function announceVisitors() {
    for (const name of Object.keys(DOORS)) {
        if (night.positions[name] !== doorRoom(name)) night.heardAtDoor.delete(name);
        else if (!night[`${DOORS[name]}DoorClosed`] && !night.heardAtDoor.has(name)) {
            night.heardAtDoor.add(name);
            playSound('sfx_animatronic_at_door.mp3');
        }
    }
}

function showTemperature(value) {
    $('temp-bar-fill').style.width = `${value}%`;
    $('temp-percentage').textContent = `${Math.floor(value)}%`;
}

// --- Synchronisation ----------------------------------------------------------------------------

/** Une seule requête à la fois ; un geste fait entre-temps part juste après. */
async function sync() {
    if (!night) return;
    if (night.syncing) { night.syncAgain = true; return; }

    const current = night;
    const opening = current.openingServerDoor;
    current.syncing = true;
    current.syncAgain = false;
    try {
        const state = await api('/game/state', {
            leftDoorClosed: current.leftDoorClosed,
            rightDoorClosed: current.rightDoorClosed,
            windowClosed: current.windowClosed,
            currentCamera: current.place === 'cameras' ? current.camera : '',
            openServerDoor: opening,
        });
        if (night !== current) return; // La nuit s'est terminée entre-temps
        if (opening) current.openingServerDoor = false;
        setHidden($('signal-lost'), true);
        receive(state);
    } catch (error) {
        if (night !== current) return;
        if (error.status === 401 || error.status === 409) {
            endNight();
            onReturnToMenu(error);
        } else {
            setHidden($('signal-lost'), false); // Le serveur ne répond pas : la prochaine seconde réessaiera
        }
    } finally {
        current.syncing = false;
        if (current.syncAgain) sync();
    }
}

function receive(state) {
    $('in-game-hour').textContent = state.currentHour;
    showTemperature(state.temperature);
    new Set(state.events).forEach((name) => playSound(`${name}.mp3`));
    footsteps(night.positions, state.positions);
    night.positions = state.positions;
    onPositions(state.positions);

    if (night.serverDoorOpen && !state.serverDoorOpen && !night.openingServerDoor) {
        night.serverDoorOpen = false;
        serverAmbience.stop();
        playSound('sfx_door_slam.mp3');
    }
    if (state.status !== 'PLAYING') {
        updatePlayer(state.progress);
        endNight();
        if (state.status === 'WON') celebrate();
        else dieFrom(state.jumpscareAnimatronic);
        return;
    }
    if (state.blackout && !night.blackout) blackOut();
    render();
}

/** Un monstre qui quitte une porte s'éloigne en marchant. */
function footsteps(before, after) {
    const left = Object.keys(DOORS).some((name) => before[name] === doorRoom(name)
        && after[name] !== doorRoom(name) && after[name] !== 'office');
    if (left) playSound('sfx_footsteps.mp3', { fadeAfter: 2_500 });
}

function endNight() {
    night?.timers.forEach((timer) => { clearInterval(timer); clearTimeout(timer); });
    night = null;
    serverAmbience.stop();
    musicBox.stop();
    phone.stop();
    setHidden($('signal-lost'), true);
}

// --- Séquences ----------------------------------------------------------------------------------

/** Coupure de courant : deux secondes de noir, puis la musique et le visage de Oneeyed. */
function blackOut() {
    goTo('desk');
    night.blackout = true;
    serverAmbience.stop();
    phone.stop();
    playSound('sfx_electric_zap.mp3');
    ['office-controls', 'door-left-zone', 'door-right-zone', 'temperature-ui'].forEach((id) => setHidden($(id), true));
    ui.view.src = officeScene('desk_blackout.webp');

    const current = night;
    let faceVisible = false;
    const flicker = () => {
        if (night !== current) return;
        faceVisible = !faceVisible;
        ui.view.src = officeScene(faceVisible ? 'desk_blackout_oneeyed.webp' : 'desk_blackout.webp');
        current.timers.push(setTimeout(flicker, 100 + Math.random() * 700));
    };
    current.timers.push(setTimeout(() => { musicBox.restart(); flicker(); }, 2_000));
}

async function showMonster(name, animation, duration) {
    const container = $('jumpscare-container');
    $('jumpscare-img').src = jumpscareImage(name);
    const scream = playSound(jumpscareSound(name), { volume: 1 });
    container.classList.add(animation);
    await wait(duration);
    return () => { stop(scream); container.classList.remove(animation); };
}

async function dieFrom(name) {
    if (!name) { showScreen('game-over-screen'); return; } // Nuit abandonnée

    const hideMonster = await showMonster(name, name === 'Redbear' ? 'redbear-active' : 'active', 2_000);
    const fade = $('fade-overlay');
    fade.style.transition = 'none';
    fade.classList.add('visible');
    await wait(100);
    hideMonster();
    showScreen('game-over-screen');
    await wait(500);
    fade.style.transition = '';
    fade.classList.remove('visible');
}

/** 6 h du matin : le 5 défile jusqu'au 6. */
async function celebrate() {
    playSound('sfx_6am.mp3', { volume: 1 });
    const roller = $('hours-roller');
    roller.style.transition = 'none';
    roller.style.transform = 'translateY(0)';
    showScreen('victory-screen');
    await wait(1_000);
    roller.style.transition = 'transform 6s ease-in-out';
    roller.style.transform = 'translateY(-8rem)';
    await wait(7_000);
    onReturnToMenu();
}

/** Golden Fabron ne laisse pas de Game Over : le jeu semble planter. */
export async function crashWithGoldenFabron() {
    if (!night) return;
    endNight();
    api('/game/gameover', {}).then(updatePlayer).catch(() => {});
    const hideMonster = await showMonster('GoldenFabron', 'golden-active', 3_000 + Math.random() * 3_000);
    hideMonster();
    onReturnToMenu();
}

// --- Outils de développement --------------------------------------------------------------------

export const refresh = () => sync();

export const setGoldenFabron = (visible) => { if (night) { night.goldenFabron = visible; render(); } };

/** Quitte la nuit en cours sans l'enregistrer côté client (le serveur l'a déjà fait). */
export const leaveNight = endNight;
