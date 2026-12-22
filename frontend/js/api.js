// Dialogue avec le serveur et mémorisation du joueur connecté.

const TOKEN = 'fnaf_jwt';
const PLAYER = 'fnaf_user';

// Le jeu et l'API partagent la même adresse, sauf avec Live Server (VS Code) qui ne sert que les fichiers.
const API = location.port === '5500' ? 'http://localhost:8080' : '';

export class ApiError extends Error {
    constructor(status, message) {
        super(message);
        this.status = status;
    }
}

/** POST si un corps est fourni, GET sinon. Lève une ApiError si le serveur refuse. */
export async function api(path, body) {
    const token = localStorage.getItem(TOKEN);
    const headers = {};
    if (token) headers.Authorization = `Bearer ${token}`;
    if (body !== undefined) headers['Content-Type'] = 'application/json';

    const response = await fetch(`${API}/api${path}`, {
        method: body === undefined ? 'GET' : 'POST',
        headers,
        body: body === undefined ? undefined : JSON.stringify(body),
    });
    const data = await response.json().catch(() => ({}));
    if (!response.ok) throw new ApiError(response.status, data.message ?? `Erreur ${response.status}`);
    return data;
}

/** Le joueur connecté, ou null. */
export function currentPlayer() {
    try {
        return localStorage.getItem(TOKEN) ? JSON.parse(localStorage.getItem(PLAYER)) : null;
    } catch {
        return null;
    }
}

export async function authenticate(action, username, password) {
    const { token, ...player } = await api(`/auth/${action}`, { username, password });
    localStorage.setItem(TOKEN, token);
    localStorage.setItem(PLAYER, JSON.stringify(player));
}

export function updatePlayer(changes) {
    localStorage.setItem(PLAYER, JSON.stringify({ ...currentPlayer(), ...changes }));
}

export function logout() {
    localStorage.removeItem(TOKEN);
    localStorage.removeItem(PLAYER);
}
