// Lets people check the password they typed.
const password = document.getElementById('password');
const reveal = document.getElementById('reveal');

reveal.addEventListener('click', () => {
    const show = password.type === 'password';
    password.type = show ? 'text' : 'password';
    reveal.textContent = show ? 'Hide' : 'Show';
    password.focus();
});
