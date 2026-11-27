import { clearAlerts, notifyError, notifySuccess } from './components/app-alerts.js';
import './components/app-header.js';
import './components/app-sidebar.js';
import { openHelpDialog } from './components/help-dialog.js';
import { closeAllModals } from './components/modal.js';
import { errorState, loadingState } from './components/states.js';
import { api, SESSION_EXPIRED } from './core/api.js';
import { APP_REFRESH, SESSIONS_CLOSED } from './core/events.js';
import { interceptLinks, NAVIGATE, navigate } from './core/router.js';
import { initShortcuts } from './core/shortcuts.js';
import { setupPage } from './pages/auth/setup-page.js';
import { adminRoutesFor, homeFor, LOGIN_PATH, matchRoute } from './routes.js';

const APP_NAME = 'Gestión Tecnológica';
const EXPIRED_MESSAGE = 'Su sesión terminó. Inicie sesión de nuevo para continuar.';
const FORBIDDEN_PATH = '/acceso-denegado';
const content = document.getElementById('contenido');
const progress = document.getElementById('progreso');
const sidebar = document.querySelector('app-sidebar');
const header = document.querySelector('app-header');

let latestRender = 0;
let signedIn = false;
let expiredNotice;
let currentRoute;
let shownPath;

const openHelp = () => {
    if (currentRoute?.help) {
        openHelpDialog({ title: currentRoute.title, steps: currentRoute.help });
    }
};

async function logout() {
    try {
        await api.logout();
    } catch (error) {
        notifyError(error);
        return;
    }
    signedIn = false;
    clearAlerts();
    notifySuccess('Sesión cerrada correctamente.');
    navigate('/');
}

function show(view, title, focusTarget) {
    content.replaceChildren(view);
    document.title = title ? `${title} · ${APP_NAME}` : APP_NAME;
    if (focusTarget) {
        view.querySelector(focusTarget)?.focus({ preventScroll: true });
    }
}

function redirectFor(route, session) {
    if (route.access === 'guest') {
        return session && homeFor(session);
    }
    if (!route.access) {
        return null;
    }
    if (!session) {
        return LOGIN_PATH;
    }
    if (route.access === 'customer') {
        return session.nombre ? null : homeFor(session);
    }
    if (!session.permisos.length || (route.permission && !session.permisos.includes(route.permission))) {
        return FORBIDDEN_PATH;
    }
    return route.permission ? null : homeFor(session);
}

function applyLayout(layout, session, route) {
    document.body.dataset.layout = layout;
    sidebar.hideMenu();
    if (layout === 'panel') {
        sidebar.update({
            session,
            routes: adminRoutesFor(session.permisos),
            current: route.pattern,
            onHelp: openHelp,
            onLogout: logout,
        });
    } else if (layout === 'publico') {
        header.update({
            session,
            current: route.pattern,
            panelPath: session?.permisos.length ? homeFor(session) : null,
            onLogout: logout,
        });
    }
}

async function showRoute({ route, params }, session, isCurrent, navigated) {
    const path = location.pathname;
    currentRoute = route;
    applyLayout(route.permission ? 'panel' : 'publico', session, route);
    if (path !== shownPath) {
        shownPath = path;
        show(loadingState(), route.title);
    }
    let notice;
    if (route.pattern === LOGIN_PATH) {
        [notice, expiredNotice] = [expiredNotice, undefined];
    }
    const view = await route.page({ session, params, notice });
    if (isCurrent()) {
        show(view, route.title, route.focus ?? (navigated && 'h1'));
    }
}

async function render(event) {
    const renderId = ++latestRender;
    const isCurrent = () => renderId === latestRender;
    const navigated = event?.type === NAVIGATE || event?.type === 'popstate';
    closeAllModals();
    progress.classList.add('activa');
    try {
        const { requiereAdministrador, sesion } = await api.getStatus();
        if (!isCurrent()) {
            return;
        }
        if (requiereAdministrador && !sesion?.permisos.length) {
            shownPath = undefined;
            document.body.dataset.layout = 'configuracion';
            show(setupPage(), 'Configuración inicial', 'input');
            return;
        }

        const found = matchRoute(location.pathname);
        if (!found) {
            navigate('/', { replace: true });
            return;
        }
        if (signedIn && !sesion) {
            if (found.route.access && found.route.access !== 'guest') {
                expiredNotice = EXPIRED_MESSAGE;
            } else {
                notifyError({ message: EXPIRED_MESSAGE });
            }
        }
        signedIn = Boolean(sesion);

        const redirect = redirectFor(found.route, sesion);
        if (redirect === FORBIDDEN_PATH) {
            window.location.assign(redirect);
        } else if (redirect) {
            navigate(redirect, { replace: true });
        } else {
            await showRoute(found, sesion, isCurrent, navigated);
        }
    } catch (error) {
        if (isCurrent() && error.status !== 401) {
            shownPath = undefined;
            show(errorState({ message: error.message, onRetry: () => render() }));
        }
    } finally {
        if (isCurrent()) {
            progress.classList.remove('activa');
        }
    }
}

function followLink(event) {
    window.scrollTo(0, 0);
    render(event);
}

document.getElementById('saltar').addEventListener('click', () => content.focus());
window.addEventListener(NAVIGATE, followLink);
window.addEventListener('popstate', render);
window.addEventListener(APP_REFRESH, render);
window.addEventListener(SESSIONS_CLOSED, () => {
    signedIn = false;
});
window.addEventListener(SESSION_EXPIRED, () => {
    if (signedIn) {
        render();
    }
});
interceptLinks();
initShortcuts({ openHelp });
render();
