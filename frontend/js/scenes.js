// Quelle image montrer ? Fonctions pures, vérifiées par tests/scenes.test.js.

export const CAMERAS = [
    'ext_01', 'int_01', 'int_02', 'esc_01', 'int_03', 'esc_02', 'int_04', 'esc_03', 'int_05', 'ext_02', 'ext_03',
];

export const SPAWN_POSITIONS = { Bluebear: 'ext_03', Redbear: 'ext_03', Oneeyed: 'ext_03', Burncap: 'ext_01_0' };

export const officeScene = (name) => `img/office/desk/${name}`;

/** Le bureau, selon les portes fermées et les monstres qui attendent derrière celles restées ouvertes. */
export function officeImage({ leftDoorClosed, rightDoorClosed, positions }) {
    if (leftDoorClosed && rightDoorClosed) return officeScene('desk_closed.webp');

    const left = !leftDoorClosed && positions.Redbear === 'porte_gauche' ? '_redbear_left' : '';
    const visitor = ['Bluebear', 'Oneeyed'].find((name) => positions[name] === 'porte_droite');
    const right = !rightDoorClosed && visitor ? `_${visitor.toLowerCase()}_right` : '';
    const doors = leftDoorClosed ? 'left_closed' : rightDoorClosed ? 'right_closed' : 'open';

    const name = `desk_${doors}${left}${right}`;
    return officeScene(name === 'desk_open' ? 'desk_open.png' : `${name}.webp`);
}

export const windowImage = (closed) => `img/office/window/window_${closed ? 'closed' : 'open'}.webp`;

/** Ce que filme une caméra. */
export function cameraImage(camera, { positions, serverDoorOpen, goldenFabron }) {
    const image = (suffix) => `img/cameras/${camera}/cam_${camera}${suffix}.webp`;

    switch (camera) {
        case 'int_01': // Salle des serveurs
            if (goldenFabron) return image('_golden_fabron');
            return image(serverDoorOpen ? '_open' : '_empty');
        case 'int_04': // Boîte à musique : on entend Oneeyed, on ne le voit pas
            return image('');
        case 'ext_01': { // Burncap escalade la façade
            const phase = Number(positions.Burncap.at(-1));
            return image(phase ? `_burncap_0${phase}` : '_empty');
        }
        case 'ext_03': // Le CROUS se vide dans l'ordre : Bluebear, Redbear, Oneeyed
            if (positions.Oneeyed !== camera) return image('_empty');
            if (positions.Redbear !== camera) return image('_redbear_out');
            return image(positions.Bluebear === camera ? '_full' : '_bluebear_out');
        default: {
            const visitor = ['Oneeyed', 'Redbear', 'Bluebear'].find((name) => positions[name] === camera);
            return image(visitor ? `_${visitor.toLowerCase()}` : '_empty');
        }
    }
}

export const jumpscareImage = (name) => `img/jumpscares/jumpscare_${name.toLowerCase()}.png`;

export function jumpscareSound(name) {
    if (name === 'GoldenFabron') return 'jumpscare_golden_fabron.mp3';
    return `jumpscare_${name.toLowerCase()}.${name === 'Burncap' ? 'm4a' : 'mp3'}`;
}
