// Used on every page: coloured initials, friendly times, scroll animations and the phone menu.

/** Gives a person the same colour every time. */
function dressAvatar(element, person) {
    let sum = 0;
    for (const letter of person) sum = (sum * 31 + letter.codePointAt(0)) % 997;
    element.classList.add(`tone-${sum % 6}`);
    element.textContent = person[0].toUpperCase();
}

for (const avatar of document.querySelectorAll('[data-person]')) {
    dressAvatar(avatar, avatar.dataset.person);
}

/** "today at 9:40 PM", "yesterday at 9:40 PM" or "on 21 December". */
for (const time of document.querySelectorAll('[data-time]')) {
    const date = new Date(Number(time.dataset.time));
    const yesterday = new Date();
    yesterday.setDate(yesterday.getDate() - 1);
    const clock = date.toLocaleTimeString([], { hour: 'numeric', minute: '2-digit' });
    time.dateTime = date.toISOString();
    if (date.toDateString() === new Date().toDateString()) time.textContent = `today at ${clock}`;
    else if (date.toDateString() === yesterday.toDateString()) time.textContent = `yesterday at ${clock}`;
    else time.textContent = `on ${date.toLocaleDateString([], { day: 'numeric', month: 'long' })}`;
}

const address = document.getElementById('address');
if (address) address.textContent = new URL('home', location.href).href;

// Things marked "reveal" pop in, one after another, when they scroll into view.
document.documentElement.classList.add('js');
const watcher = new IntersectionObserver((entries) => {
    const arriving = entries.filter((entry) => entry.isIntersecting);
    arriving.forEach(({ target }, index) => {
        target.style.animationDelay = `${index * 90}ms`;
        target.classList.add('seen');
        watcher.unobserve(target);
    });
}, { threshold: 0.15 });
for (const element of document.querySelectorAll('.reveal')) watcher.observe(element);

// The side panel slides in on phones.
const openButton = document.getElementById('open-rooms');

function showSidebar(open) {
    document.body.classList.toggle('rooms-open', open);
    openButton.setAttribute('aria-expanded', open);
    if (open) document.querySelector('#sidebar [aria-current]').focus();
    else openButton.focus();
}

if (openButton) {
    openButton.addEventListener('click', () => showSidebar(true));
    document.getElementById('backdrop').addEventListener('click', () => showSidebar(false));
    document.addEventListener('keydown', (event) => {
        if (event.key === 'Escape' && document.body.classList.contains('rooms-open')) showSidebar(false);
    });
}
