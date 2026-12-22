// Tous les sons du jeu passent par ici, pour pouvoir les couper d'un seul geste.

const MUTED = 'fnaf_muted';
const playing = new Set();
let muted = localStorage.getItem(MUTED) === '1';

const between = (min, max) => min + Math.random() * (max - min);

export const isMuted = () => muted;

export function toggleMute() {
    muted = !muted;
    localStorage.setItem(MUTED, muted ? '1' : '0');
    playing.forEach((audio) => { audio.muted = muted; });
    return muted;
}

function load(filename, { volume = 0.8, loop = false } = {}) {
    const audio = new Audio(`sound_effect/${filename}`);
    audio.volume = volume;
    audio.loop = loop;
    return audio;
}

function play(audio) {
    audio.muted = muted;
    playing.add(audio);
    audio.addEventListener('ended', () => playing.delete(audio), { once: true });
    // La lecture échoue si le navigateur attend un premier clic : le jeu continue sans ce son.
    audio.play().catch(() => playing.delete(audio));
    return audio;
}

export function stop(audio) {
    if (!audio) return;
    audio.pause();
    audio.currentTime = 0;
    playing.delete(audio);
}

/** Joue un bruitage. Avec fadeAfter, il s'éteint en fondu après ce délai (ms). */
export function playSound(filename, { volume, fadeAfter } = {}) {
    const audio = play(load(filename, { volume }));
    if (fadeAfter) {
        setTimeout(() => {
            const fade = setInterval(() => {
                if (audio.volume > 0.1) audio.volume -= 0.1;
                else { clearInterval(fade); stop(audio); }
            }, 50);
        }, fadeAfter);
    }
    return audio;
}

/** Le ronronnement des serveurs, entrecoupé de silences. */
export const serverAmbience = {
    audio: load('ambiance_server_room.mp3', { volume: 0.15, loop: true }),
    timer: null,

    start() {
        this.stop();
        play(this.audio);
        this.timer = setTimeout(() => {
            this.audio.pause();
            this.timer = setTimeout(() => this.start(), between(8_000, 15_000));
        }, between(10_000, 25_000));
    },

    stop() {
        clearTimeout(this.timer);
        stop(this.audio);
    },
};

/** La boîte à musique de Oneeyed : discrète sur la caméra INT 4, assourdissante dans le noir. */
export const musicBox = {
    audio: load('music_oneeyed.mp3', { volume: 1 }),

    setPlaying(on) {
        if (on && this.audio.paused) play(this.audio);
        if (!on && !this.audio.paused) this.audio.pause();
    },

    restart() {
        this.stop();
        play(this.audio);
    },

    stop() { stop(this.audio); },
};

/** Le téléphone du bureau, qui sonne au début des trois premières nuits. */
export const phone = {
    button: document.getElementById('btn-phone'),
    ring: load('sfx_phone_ring_loop.mp3', { loop: true }),
    voice: null,
    timer: null,
    night: 0,

    /** Sonne deux secondes après le début de la nuit, puis renonce au bout de 17 s. */
    schedule(night) {
        this.stop();
        if (night > 3) return;
        this.night = night;
        this.timer = setTimeout(() => {
            this.show('📞 Décrocher', 'ringing');
            play(this.ring);
            this.timer = setTimeout(() => this.stop(), 17_000);
        }, 2_000);
    },

    toggle() {
        if (this.voice) {
            this.hangUp();
            return;
        }
        clearTimeout(this.timer);
        stop(this.ring);
        this.voice = play(load(`phone_guy_${this.night}.mp3`));
        this.voice.addEventListener('ended', () => this.hangUp(), { once: true });
        this.show('📵 Raccrocher', 'active-call');
    },

    hangUp() {
        playSound('sfx_phone_hangup.mp3');
        this.stop();
    },

    show(label, state) {
        this.button.textContent = label;
        this.button.classList.remove('hidden', 'ringing', 'active-call');
        this.button.classList.add(state);
    },

    stop() {
        clearTimeout(this.timer);
        stop(this.ring);
        stop(this.voice);
        this.voice = null;
        this.button.classList.add('hidden');
    },
};
