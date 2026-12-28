const { base, room, me } = document.body.dataset;
const $ = (id) => document.getElementById(id);

const scroller = $('messages');
const list = $('list');
const input = $('body');
const statusLine = $('status');
const jump = $('jump');
const rooms = $('rooms');
const pageTitle = document.title;

const calm = matchMedia('(prefers-reduced-motion: reduce)');
const GROUP_GAP = 5 * 60 * 1000; // a pause longer than this starts a new group
let lastId = 0;
let group = null;       // the newest group of bubbles by one person
let lastDay = '';
let missed = 0;         // messages that arrived while scrolled up
let unreadHere = 0;     // messages that arrived while this tab was hidden
let unreadElsewhere = 0;
let following = true;   // keep the newest message in view
const people = new Set(); // everyone who has written in this room

/* ---------- Showing messages ---------- */

function dayName(date) {
    const yesterday = new Date();
    yesterday.setDate(yesterday.getDate() - 1);
    if (date.toDateString() === new Date().toDateString()) return 'Today';
    if (date.toDateString() === yesterday.toDateString()) return 'Yesterday';
    return date.toLocaleDateString([], { weekday: 'long', day: 'numeric', month: 'long' });
}

function make(tag, className, text) {
    const element = document.createElement(tag);
    if (className) element.className = className;
    if (text) element.textContent = text;
    return element;
}

/**
 * Adds the text, turning web addresses into links.
 * Uses text nodes, not innerHTML, so a message can never run as HTML or script.
 */
function fillText(bubble, text) {
    for (const part of text.split(/(https?:\/\/[^\s<>"]*[^\s<>".,!?:;)])/)) {
        if (/^https?:\/\/./.test(part)) {
            const link = make('a', '', part);
            link.href = part;
            link.target = '_blank';
            link.rel = 'noopener noreferrer';
            bubble.append(link);
        } else {
            bubble.append(part);
        }
    }
}

/** Adds a person's initial to the header the first time they write. */
function showPerson(person) {
    if (people.has(person)) return;
    people.add(person);
    const strip = $('people');
    strip.hidden = false;
    strip.setAttribute('aria-label', `Written here: ${[...people].join(', ')}`);
    if (people.size <= 5) {
        const avatar = make('span', 'avatar');
        dressAvatar(avatar, person);
        avatar.title = person;
        strip.append(avatar);
    }
}

// One to a few emoji and nothing else: shown large, without a bubble.
const onlyEmoji = /^(?:\p{Extended_Pictographic}|\p{Emoji_Modifier}|\u200d|\ufe0f|\s){1,12}$/u;

/** Adds one message. A delay (in milliseconds) makes its bubble pop in. */
function addMessage(message, delay) {
    const sent = new Date(message.sentAt);
    const mine = message.author === me;

    if (sent.toDateString() !== lastDay) {
        lastDay = sent.toDateString();
        list.append(make('p', 'day', dayName(sent)));
        group = null;
    }

    if (!group || group.author !== message.author || message.sentAt - group.sentAt > GROUP_GAP) {
        const element = make('div', mine ? 'group mine' : 'group');
        const bubbles = make('div', 'bubbles');
        const about = make('p', 'about');
        if (!mine) {
            const avatar = make('span', 'avatar');
            avatar.setAttribute('aria-hidden', 'true');
            dressAvatar(avatar, message.author);
            element.append(avatar);
            about.append(make('strong', '', message.author), ' ');
        }
        const time = make('time', '', sent.toLocaleTimeString([], { hour: 'numeric', minute: '2-digit' }));
        time.dateTime = sent.toISOString();
        about.append(time);
        bubbles.append(about);
        element.append(bubbles);
        if (delay !== undefined) {
            element.classList.add('enter');
            element.style.setProperty('--delay', `${delay}ms`);
        }
        list.append(element);
        group = { author: message.author, bubbles };
    }

    const bubble = make('p', onlyEmoji.test(message.body) ? 'bubble emoji' : 'bubble');
    bubble.title = sent.toLocaleString();
    fillText(bubble, message.body);
    if (delay !== undefined) {
        bubble.classList.add('pop');
        bubble.style.animationDelay = `${delay}ms`;
    }
    group.bubbles.append(bubble);
    group.sentAt = message.sentAt;
    showPerson(message.author);
}

/* ---------- Scrolling ---------- */

const atBottom = () => scroller.scrollHeight - scroller.scrollTop - scroller.clientHeight < 80;

function showMissed() {
    jump.hidden = missed === 0;
    jump.textContent = missed === 1 ? '1 new message' : `${missed} new messages`;
}

function toBottom(smooth) {
    following = true;
    scroller.scrollTo({ top: scroller.scrollHeight, behavior: smooth && !calm.matches ? 'smooth' : 'instant' });
    missed = 0;
    showMissed();
}

jump.addEventListener('click', () => { toBottom(true); input.focus(); });

let lastTop = 0;
scroller.addEventListener('scroll', () => {
    if (atBottom()) {
        following = true;
        if (missed) { missed = 0; showMissed(); }
    } else if (scroller.scrollTop < lastTop) {
        following = false; // only a person scrolls up
    }
    lastTop = scroller.scrollTop;
});

// Stay at the newest message when the window or the message box changes size.
new ResizeObserver(() => { if (following) toBottom(); }).observe(scroller);

/* ---------- Talking to MessagesServlet ---------- */

function showStatus(text) {
    if (statusLine.textContent !== text) statusLine.textContent = text;
    statusLine.hidden = !text;
}

async function fetchMessages(roomId, after) {
    const response = await fetch(`${base}/messages?room=${roomId}&after=${after}`);
    if (response.status === 401) location.href = `${base}/login`;
    if (!response.ok) throw new Error(response.status);
    return response.json();
}

/** Asks for anything newer than the last message we have. */
async function loadMessages() {
    try {
        const firstLoad = lastId === 0;
        const newest = await fetchMessages(room, lastId);
        const stick = firstLoad || following;
        if (firstLoad && lastId === 0 && newest.length === 100) {
            list.append(make('p', 'day', 'Showing the latest 100 messages'));
        }
        for (const [index, message] of newest.entries()) {
            if (message.id <= lastId) continue; // another request already added it
            // On opening a room, only the last few pop in, one after another.
            const place = index - Math.max(0, newest.length - 8);
            addMessage(message, firstLoad ? (place < 0 ? undefined : place * 55) : 0);
            lastId = message.id;
            if (message.author !== me && !firstLoad) {
                if (!stick) missed += 1;
                if (document.hidden) unreadHere += 1;
            }
        }
        $('empty').hidden = lastId > 0;
        if (newest.length) {
            if (stick) toBottom(!firstLoad); else showMissed();
            showTitle();
        }
        if (!document.hidden) markRead();
        showStatus('');
    } catch {
        showStatus('Can’t reach the server. Trying again…');
    }
}

/* ---------- Writing a message ---------- */

function fitInput() {
    input.style.height = 'auto';
    input.style.height = `${input.scrollHeight + 2}px`; // 2px for the border
    const left = 1000 - input.value.length;
    $('count').hidden = left > 100;
    $('count').textContent = left === 1 ? '1 character left' : `${left} characters left`;
}

input.addEventListener('input', fitInput);
input.addEventListener('keydown', (event) => {
    // isComposing: Enter is choosing a word in a Hindi or other input keyboard.
    if (event.key === 'Enter' && !event.shiftKey && !event.isComposing) {
        event.preventDefault();
        $('composer').requestSubmit();
    }
});

$('composer').addEventListener('submit', async (event) => {
    event.preventDefault();
    const body = input.value.trim();
    if (!body) return;
    input.value = '';
    fitInput();
    input.focus();
    try {
        const response = await fetch(`${base}/messages`, {
            method: 'POST',
            body: new URLSearchParams({ room, body }),
        });
        if (!response.ok) throw new Error(response.status);
    } catch {
        // Put the text back so it can be sent again.
        input.value = input.value ? `${body}\n${input.value}` : body;
        fitInput();
        showStatus('Your message wasn’t sent. Try again.');
        return;
    }
    await loadMessages();
    toBottom(true);
});

/* ---------- Other rooms: new rooms and unread counts ---------- */

// The last message seen in each room is remembered in this browser.
const seenKey = (roomId) => `mini-chat:${me}:${roomId}`;

function markRead() {
    localStorage.setItem(seenKey(room), lastId);
    if (unreadHere) { unreadHere = 0; showTitle(); }
}

function showTitle() {
    const total = unreadHere + unreadElsewhere;
    document.title = total ? `(${total}) ${pageTitle}` : pageTitle;
}

function countText(count) {
    return count >= 100 ? '99+' : String(count);
}

async function refreshRooms() {
    try {
        // Ask ChatServlet for the page again and pick out rooms we don't list yet.
        const response = await fetch(`${base}/chat?room=${room}`);
        if (!response.ok || response.redirected) return;
        const page = new DOMParser().parseFromString(await response.text(), 'text/html');
        for (const link of page.querySelectorAll('#rooms a')) {
            if (!rooms.querySelector(`[data-id="${link.dataset.id}"]`)) {
                rooms.append(document.importNode(link, true));
            }
        }

        let total = 0;
        for (const link of rooms.querySelectorAll('a:not([aria-current])')) {
            const seen = localStorage.getItem(seenKey(link.dataset.id)) || 0;
            const unread = (await fetchMessages(link.dataset.id, seen))
                .filter((message) => message.author !== me).length;
            total += unread;
            const old = link.querySelector('.badge');
            if (old && unread && old.firstChild.data === countText(unread)) continue;
            old?.remove();
            if (unread) {
                const badge = make('span', 'badge', countText(unread));
                badge.append(make('span', 'sr-only', ' unread'));
                link.append(badge);
            }
        }
        unreadElsewhere = total;
        $('total-unread').hidden = total === 0;
        $('total-unread').textContent = countText(total);
        showTitle();
    } catch {
        // loadMessages already tells the person when the server can't be reached.
    }
}

/** Runs a task, waits, then runs it again, so slow requests never pile up. */
async function repeat(task, wait) {
    await task();
    setTimeout(() => repeat(task, wait), wait);
}

/* ---------- Start ---------- */

document.addEventListener('visibilitychange', () => { if (!document.hidden) markRead(); });

repeat(loadMessages, 1500);
repeat(refreshRooms, 5000);
