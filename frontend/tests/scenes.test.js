// node --test frontend/tests — toute image ou tout son demandé par le jeu doit exister.

import assert from 'node:assert/strict';
import { existsSync, readFileSync } from 'node:fs';
import { test } from 'node:test';
import {
    CAMERAS, SPAWN_POSITIONS, cameraImage, jumpscareImage, jumpscareSound, officeImage, windowImage,
} from '../js/scenes.js';

const FRONTEND = new URL('../', import.meta.url);
const MONSTERS = ['Bluebear', 'Redbear', 'Oneeyed', 'Burncap', 'GoldenFabron'];
const PATHS = {
    Bluebear: ['ext_03', 'ext_02', 'int_05', 'int_03', 'esc_01', 'porte_droite', 'office'],
    Redbear: ['ext_03', 'ext_02', 'int_05', 'esc_03', 'esc_02', 'int_02', 'porte_gauche', 'office'],
    Oneeyed: ['ext_03', 'ext_02', 'int_05', 'int_04', 'int_03', 'esc_01', 'porte_droite', 'office'],
    Burncap: ['ext_01_0', 'ext_01_1', 'ext_01_2', 'ext_01_3', 'office'],
};

const exists = (path) => assert.ok(existsSync(new URL(path, FRONTEND)), `Fichier manquant : ${path}`);

function* everyPosition() {
    for (const Bluebear of PATHS.Bluebear)
        for (const Redbear of PATHS.Redbear)
            for (const Oneeyed of PATHS.Oneeyed)
                for (const Burncap of PATHS.Burncap) yield { Bluebear, Redbear, Oneeyed, Burncap };
}

test('chaque situation possible au bureau et aux caméras a son image', () => {
    const images = new Set();
    for (const positions of everyPosition()) {
        for (const leftDoorClosed of [true, false])
            for (const rightDoorClosed of [true, false]) images.add(officeImage({ leftDoorClosed, rightDoorClosed, positions }));
        for (const camera of CAMERAS)
            for (const serverDoorOpen of [true, false])
                for (const goldenFabron of [true, false]) images.add(cameraImage(camera, { positions, serverDoorOpen, goldenFabron }));
    }
    [windowImage(true), windowImage(false)].forEach((image) => images.add(image));
    images.forEach(exists);
});

test('chaque monstre a son visage et son cri', () => {
    MONSTERS.forEach((name) => {
        exists(jumpscareImage(name));
        exists(`sound_effect/${jumpscareSound(name)}`);
    });
});

test('les images racontent la bonne histoire', () => {
    const office = (doors, positions) => officeImage({
        leftDoorClosed: false, rightDoorClosed: false, ...doors, positions: { ...SPAWN_POSITIONS, ...positions },
    });
    assert.match(office({}, {}), /desk_open\.webp$/);
    assert.match(office({}, { Redbear: 'porte_gauche', Oneeyed: 'porte_droite' }), /desk_open_redbear_left_oneeyed_right/);
    assert.match(office({ leftDoorClosed: true }, { Redbear: 'porte_gauche' }), /desk_left_closed\.webp$/);
    assert.match(office({ rightDoorClosed: true }, { Redbear: 'porte_gauche' }), /desk_right_closed_redbear_left/);

    const spawn = (positions) => cameraImage('ext_03', { positions: { ...SPAWN_POSITIONS, ...positions } });
    assert.match(spawn({}), /_full/);
    assert.match(spawn({ Bluebear: 'ext_02' }), /_bluebear_out/);
    assert.match(spawn({ Bluebear: 'int_05', Redbear: 'ext_02' }), /_redbear_out/);
});

test('les bruitages cités dans le code et les identifiants du HTML existent', () => {
    const html = readFileSync(new URL('index.html', FRONTEND), 'utf8');
    const ids = new Set([...html.matchAll(/id="([^"]+)"/g)].map((match) => match[1]));
    for (const file of ['main.js', ...['api', 'audio', 'dev', 'menu', 'night', 'screens'].map((name) => `js/${name}.js`)]) {
        const code = readFileSync(new URL(file, FRONTEND), 'utf8');
        for (const [, id] of code.matchAll(/(?:\$|getElementById)\('([^']+)'\)/g)) assert.ok(ids.has(id), `${file} cherche #${id}`);
        for (const [, sound] of code.matchAll(/'([a-z0-9_]+\.(?:mp3|m4a))'/g)) exists(`sound_effect/${sound}`);
    }
    for (const [, src] of html.matchAll(/(?:src|href)="((?:img|assets)[^"]+)"/g)) exists(src);
});
