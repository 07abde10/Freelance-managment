// Filtre les lignes du tableau selon le texte saisi dans le champ de recherche
(function () {
    const champ = document.getElementById('recherche');
    if (!champ) return;
    const lignes = document.querySelectorAll('tbody tr');
    const vide = document.getElementById('aucun-resultat');
    const normaliser = texte => texte.toLowerCase().normalize('NFD').replace(/[\u0300-\u036f]/g, '');

    champ.addEventListener('input', function () {
        const terme = normaliser(champ.value.trim());
        let visibles = 0;
        lignes.forEach(ligne => {
            const texte = Array.from(ligne.querySelectorAll('td:not(.actions)'), td => td.textContent).join(' ');
            ligne.hidden = !normaliser(texte).includes(terme);
            if (!ligne.hidden) visibles++;
        });
        vide.hidden = visibles > 0;
        document.querySelector('table').hidden = visibles === 0;
    });
})();
