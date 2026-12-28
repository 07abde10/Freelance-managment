// Affiche ou masque un champ de mot de passe avec un bouton
(function () {
    document.querySelectorAll('[data-afficher]').forEach(function (bouton) {
        const cible = document.getElementById(bouton.getAttribute('data-afficher'));
        if (!cible) return;
        bouton.addEventListener('click', function () {
            const visible = cible.type === 'text';
            cible.type = visible ? 'password' : 'text';
            bouton.textContent = visible ? 'Afficher' : 'Masquer';
            bouton.setAttribute('aria-pressed', String(!visible));
        });
    });
})();
