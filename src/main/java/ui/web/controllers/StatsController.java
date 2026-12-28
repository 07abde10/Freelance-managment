package ui.web.controllers;

import jakarta.servlet.http.HttpSession;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import model.Client;
import model.Projet;
import model.Transaction;
import service.ClientService;
import service.ProjetService;
import service.TransactionService;

@Controller
public class StatsController {

    private static final String[] PALETTE = {
        "#2563eb", "#b45309", "#15803d", "#7c3aed", "#0891b2", "#be185d", "#64748b", "#ca8a04"
    };
    private static final double DONUT_CX = 64;
    private static final double DONUT_CY = 64;
    private static final double DONUT_R = 50;

    private final TransactionService transactionService = new TransactionService();
    private final ProjetService projetService = new ProjetService();
    private final ClientService clientService = new ClientService();

    private boolean autorise(HttpSession session) {
        return Contexte.connecte(session);
    }

    @GetMapping("/stats")
    public String stats(Model model, HttpSession session) throws Exception {
        if (!autorise(session)) {
            return "redirect:/login";
        }
        Integer proprietaire = Contexte.proprietaire(session);
        model.addAttribute("title", "Stats");

        BigDecimal revenus = transactionService.totalRevenus(proprietaire);
        BigDecimal depenses = transactionService.totalDepenses(proprietaire);
        BigDecimal solde = revenus.subtract(depenses);
        BigDecimal marge = BigDecimal.ZERO;
        if (revenus.compareTo(BigDecimal.ZERO) > 0) {
            marge = solde.multiply(BigDecimal.valueOf(100))
                    .divide(revenus, 1, RoundingMode.HALF_UP);
        }
        model.addAttribute("revenus", revenus);
        model.addAttribute("depenses", depenses);
        model.addAttribute("solde", solde);
        model.addAttribute("marge", marge);

        List<Transaction> transactions = transactionService.lister(proprietaire);
        List<Projet> projets = projetService.lister(proprietaire);
        List<Client> clients = clientService.lister(proprietaire);

        Map<Integer, String> projetNoms = new HashMap<>();
        for (Projet p : projets) {
            projetNoms.put(p.getId(), p.getNom());
        }
        Map<Integer, String> clientNoms = new HashMap<>();
        for (Client c : clients) {
            clientNoms.put(c.getId(), c.getNom());
        }

        Map<Integer, BigDecimal> revenusParProjet = new HashMap<>();
        for (Transaction t : transactions) {
            if ("Revenu".equals(t.getType()) && t.getProjetId() != null) {
                revenusParProjet.merge(t.getProjetId(), t.getMontant(), BigDecimal::add);
            }
        }
        BigDecimal totalBudget = BigDecimal.ZERO;
        BigDecimal resteARecevoir = BigDecimal.ZERO;
        for (Projet p : projets) {
            BigDecimal budget = p.getBudget() != null ? p.getBudget() : BigDecimal.ZERO;
            totalBudget = totalBudget.add(budget);
            resteARecevoir = resteARecevoir.add(budget.subtract(
                    revenusParProjet.getOrDefault(p.getId(), BigDecimal.ZERO)));
        }
        model.addAttribute("totalBudget", totalBudget);
        model.addAttribute("resteARecevoir", resteARecevoir);
        model.addAttribute("nbClients", clients.size());

        // ---- Activité mensuelle : histogramme SVG (12 derniers mois actifs) ----
        Map<YearMonth, BigDecimal[]> parMois = new TreeMap<>();
        for (Transaction t : transactions) {
            if (t.getDate() == null) {
                continue;
            }
            YearMonth ym = YearMonth.from(t.getDate());
            BigDecimal[] valeurs = parMois.computeIfAbsent(ym,
                    k -> new BigDecimal[]{BigDecimal.ZERO, BigDecimal.ZERO});
            if ("Revenu".equals(t.getType())) {
                valeurs[0] = valeurs[0].add(t.getMontant());
            } else if ("Depense".equals(t.getType())) {
                valeurs[1] = valeurs[1].add(t.getMontant());
            }
        }
        List<YearMonth> moisCles = new ArrayList<>(parMois.keySet());
        if (moisCles.size() > 12) {
            moisCles = moisCles.subList(moisCles.size() - 12, moisCles.size());
        }
        BigDecimal maxMois = BigDecimal.ZERO;
        for (YearMonth ym : moisCles) {
            BigDecimal[] v = parMois.get(ym);
            maxMois = maxMois.max(v[0]).max(v[1]);
        }
        BigDecimal maxAxe = arrondirMax(maxMois);

        final int chartWidth = 640;
        final int chartHeight = 190;
        final int margeGauche = 52;
        final int margeDroite = 10;
        final int margeHaut = 10;
        final int margeBas = 28;
        final int largeurPlot = chartWidth - margeGauche - margeDroite;
        final int hauteurPlot = chartHeight - margeHaut - margeBas;
        final int baseY = margeHaut + hauteurPlot;

        DateTimeFormatter formatCourt = DateTimeFormatter.ofPattern("MMM yy", Locale.FRENCH);
        DateTimeFormatter formatLong = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.FRENCH);

        List<Map<String, Object>> barres = new ArrayList<>();
        int nbMois = moisCles.size();
        double largeurGroupe = nbMois > 0 ? (double) largeurPlot / nbMois : largeurPlot;
        double largeurBarre = Math.min(14, Math.max(3, largeurGroupe * 0.24));
        for (int i = 0; i < nbMois; i++) {
            YearMonth ym = moisCles.get(i);
            BigDecimal[] v = parMois.get(ym);
            double hRevenu = maxAxe.doubleValue() > 0
                    ? v[0].doubleValue() / maxAxe.doubleValue() * hauteurPlot : 0;
            double hDepense = maxAxe.doubleValue() > 0
                    ? v[1].doubleValue() / maxAxe.doubleValue() * hauteurPlot : 0;
            if (v[0].signum() > 0) {
                hRevenu = Math.max(hRevenu, 1.5);
            }
            if (v[1].signum() > 0) {
                hDepense = Math.max(hDepense, 1.5);
            }
            double centre = margeGauche + largeurGroupe * (i + 0.5);
            String labelCourt = capitaliser(ym.atDay(1).format(formatCourt));
            String labelLong = capitaliser(ym.atDay(1).format(formatLong));

            Map<String, Object> b = new LinkedHashMap<>();
            b.put("label", labelCourt);
            b.put("centre", coord(centre));
            b.put("xRevenu", coord(centre - largeurBarre - 1));
            b.put("yRevenu", coord(baseY - hRevenu));
            b.put("hRevenu", coord(hRevenu));
            b.put("xDepense", coord(centre + 1));
            b.put("yDepense", coord(baseY - hDepense));
            b.put("hDepense", coord(hDepense));
            b.put("largeur", coord(largeurBarre));
            b.put("tooltipRevenu", labelLong + " — Revenus : " + formaterMontant(v[0]));
            b.put("tooltipDepense", labelLong + " — Dépenses : " + formaterMontant(v[1]));
            barres.add(b);
        }

        List<Map<String, Object>> grille = new ArrayList<>();
        for (int i = 0; i <= 5; i++) {
            BigDecimal valeur = maxAxe.multiply(BigDecimal.valueOf(i))
                    .divide(BigDecimal.valueOf(5), 4, RoundingMode.HALF_UP);
            double y = baseY - (maxAxe.doubleValue() > 0
                    ? valeur.doubleValue() / maxAxe.doubleValue() * hauteurPlot : 0);
            Map<String, Object> g = new LinkedHashMap<>();
            g.put("y", coord(y));
            g.put("label", formaterAxe(valeur));
            grille.add(g);
        }
        Map<String, Object> moisChart = new LinkedHashMap<>();
        moisChart.put("barres", barres);
        moisChart.put("grille", grille);
        moisChart.put("gauche", coord(margeGauche));
        moisChart.put("droite", coord(chartWidth - margeDroite));
        model.addAttribute("moisChart", moisChart);

        // ---- Dépenses par projet : donut SVG ----
        Map<Integer, BigDecimal> depensesParProjetBrut = new HashMap<>();
        for (Transaction t : transactions) {
            if ("Depense".equals(t.getType())) {
                Integer cle = t.getProjetId() != null ? t.getProjetId() : 0;
                depensesParProjetBrut.merge(cle, t.getMontant(), BigDecimal::add);
            }
        }
        List<Map.Entry<Integer, BigDecimal>> entreesDepenses =
                new ArrayList<>(depensesParProjetBrut.entrySet());
        entreesDepenses.sort((a, b) -> b.getValue().compareTo(a.getValue()));
        List<Map<String, Object>> depensesParProjet = new ArrayList<>();
        for (int i = 0; i < entreesDepenses.size(); i++) {
            Map.Entry<Integer, BigDecimal> e = entreesDepenses.get(i);
            String nom = e.getKey() == 0
                    ? "Sans projet"
                    : projetNoms.getOrDefault(e.getKey(), "Projet supprimé");
            int part = pourcentage(e.getValue(), depenses);
            Map<String, Object> d = new LinkedHashMap<>();
            d.put("nom", nom);
            d.put("montant", e.getValue());
            d.put("part", part);
            d.put("couleur", PALETTE[i % PALETTE.length]);
            d.put("tooltip", nom + " : " + formaterMontant(e.getValue()) + " (" + part + " %)");
            depensesParProjet.add(d);
        }
        if (!depensesParProjet.isEmpty()) {
            remplirDonut(depensesParProjet, "montant", depenses.doubleValue());
        }
        model.addAttribute("depensesParProjet", depensesParProjet);
        model.addAttribute("totalDepensesCentre", formaterCompact(depenses));

        // ---- Rentabilité par projet ----
        List<Map<String, Object>> rentabiliteProjets = new ArrayList<>();
        for (Projet p : projets) {
            BigDecimal rev = revenusParProjet.getOrDefault(p.getId(), BigDecimal.ZERO);
            BigDecimal dep = depensesParProjetBrut.getOrDefault(p.getId(), BigDecimal.ZERO);
            BigDecimal soldeProjet = rev.subtract(dep);
            BigDecimal margeProjet = null;
            if (rev.compareTo(BigDecimal.ZERO) > 0) {
                margeProjet = soldeProjet.multiply(BigDecimal.valueOf(100))
                        .divide(rev, 1, RoundingMode.HALF_UP);
            }
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("nom", p.getNom());
            row.put("client", p.getClientId() != null
                    ? clientNoms.getOrDefault(p.getClientId(), "Client supprimé")
                    : "Sans client");
            row.put("statut", p.getStatut());
            row.put("classe", "Terminé".equals(p.getStatut()) ? "status-fini"
                    : ("En cours".equals(p.getStatut()) ? "status-actif" : ""));
            row.put("budget", p.getBudget() != null ? p.getBudget() : BigDecimal.ZERO);
            row.put("revenus", rev);
            row.put("depenses", dep);
            row.put("solde", soldeProjet);
            row.put("marge", margeProjet);
            rentabiliteProjets.add(row);
        }
        rentabiliteProjets.sort((a, b) -> {
            int cmp = ((BigDecimal) b.get("revenus")).compareTo((BigDecimal) a.get("revenus"));
            if (cmp != 0) {
                return cmp;
            }
            return ((String) a.get("nom")).compareToIgnoreCase((String) b.get("nom"));
        });
        model.addAttribute("rentabiliteProjets", rentabiliteProjets);

        // ---- Plus grosses dépenses ----
        List<Transaction> depensesTriees = new ArrayList<>();
        for (Transaction t : transactions) {
            if ("Depense".equals(t.getType())) {
                depensesTriees.add(t);
            }
        }
        depensesTriees.sort((a, b) -> b.getMontant().compareTo(a.getMontant()));
        DateTimeFormatter formatDate = DateTimeFormatter.ofPattern("dd/MM/yyyy", Locale.FRENCH);
        List<Map<String, Object>> topDepenses = new ArrayList<>();
        for (int i = 0; i < Math.min(5, depensesTriees.size()); i++) {
            Transaction t = depensesTriees.get(i);
            Map<String, Object> d = new LinkedHashMap<>();
            d.put("date", t.getDate() != null ? t.getDate().format(formatDate) : "-");
            d.put("description", t.getDescription() == null || t.getDescription().isBlank()
                    ? "Sans description" : t.getDescription());
            d.put("projet", t.getProjetId() != null
                    ? projetNoms.getOrDefault(t.getProjetId(), "Projet supprimé")
                    : "Sans projet");
            d.put("montant", t.getMontant());
            topDepenses.add(d);
        }
        model.addAttribute("topDepenses", topDepenses);

        // ---- Projets par statut : donut SVG ----
        Map<String, Integer> statutsBruts = new LinkedHashMap<>();
        statutsBruts.put("En attente", 0);
        statutsBruts.put("En cours", 0);
        statutsBruts.put("Terminé", 0);
        for (Projet p : projets) {
            statutsBruts.merge(p.getStatut(), 1, Integer::sum);
        }
        int totalProjets = projets.size();
        List<Map<String, Object>> statutsProjets = new ArrayList<>();
        for (Map.Entry<String, Integer> e : statutsBruts.entrySet()) {
            if (e.getValue() == 0) {
                continue;
            }
            String statut = e.getKey();
            int part = totalProjets > 0
                    ? (int) Math.round(e.getValue() * 100.0 / totalProjets) : 0;
            Map<String, Object> s = new LinkedHashMap<>();
            s.put("statut", statut);
            s.put("nombre", e.getValue());
            s.put("pct", part);
            s.put("couleur", couleurStatut(statut));
            s.put("tooltip", statut + " : " + e.getValue()
                    + (e.getValue() == 1 ? " projet" : " projets") + " (" + part + " %)");
            statutsProjets.add(s);
        }
        if (!statutsProjets.isEmpty()) {
            remplirDonut(statutsProjets, "nombre", totalProjets);
        }
        model.addAttribute("statutsProjets", statutsProjets);
        model.addAttribute("totalProjets", totalProjets);

        // ---- Revenus par client ----
        Map<Integer, Integer> nbProjetsParClient = new HashMap<>();
        Map<Integer, BigDecimal> revenusParClient = new HashMap<>();
        for (Projet p : projets) {
            if (p.getClientId() != null) {
                nbProjetsParClient.merge(p.getClientId(), 1, Integer::sum);
                revenusParClient.merge(p.getClientId(),
                        revenusParProjet.getOrDefault(p.getId(), BigDecimal.ZERO),
                        BigDecimal::add);
            }
        }
        List<Map<String, Object>> clientsStats = new ArrayList<>();
        for (Client c : clients) {
            int nb = nbProjetsParClient.getOrDefault(c.getId(), 0);
            if (nb == 0) {
                continue;
            }
            BigDecimal rev = revenusParClient.getOrDefault(c.getId(), BigDecimal.ZERO);
            BigDecimal part = BigDecimal.ZERO;
            if (revenus.compareTo(BigDecimal.ZERO) > 0) {
                part = rev.multiply(BigDecimal.valueOf(100))
                        .divide(revenus, 1, RoundingMode.HALF_UP);
            }
            Map<String, Object> cs = new LinkedHashMap<>();
            cs.put("nom", c.getNom());
            cs.put("nbProjets", nb);
            cs.put("revenus", rev);
            cs.put("part", part);
            clientsStats.add(cs);
        }
        clientsStats.sort((a, b) -> {
            int cmp = ((BigDecimal) b.get("revenus")).compareTo((BigDecimal) a.get("revenus"));
            if (cmp != 0) {
                return cmp;
            }
            return ((String) a.get("nom")).compareToIgnoreCase((String) b.get("nom"));
        });
        BigDecimal maxClient = clientsStats.isEmpty()
                ? BigDecimal.ZERO : (BigDecimal) clientsStats.get(0).get("revenus");
        for (Map<String, Object> cs : clientsStats) {
            cs.put("pct", pourcentage((BigDecimal) cs.get("revenus"), maxClient));
        }
        model.addAttribute("clientsStats", clientsStats);

        return "stats/index";
    }

    // Calcule les arcs SVG des tranches d'un donut.
    private void remplirDonut(List<Map<String, Object>> elements, String cleValeur, double total) {
        double cumul = 0;
        for (Map<String, Object> e : elements) {
            Number nombre = (Number) e.get(cleValeur);
            double valeur = nombre == null ? 0 : nombre.doubleValue();
            double fraction = total > 0 ? valeur / total : 0;
            boolean plein = fraction >= 0.9999;
            e.put("plein", plein);
            if (plein) {
                e.put("chemin", "");
            } else {
                double angle1 = -Math.PI / 2 + cumul * 2 * Math.PI;
                double angle2 = -Math.PI / 2 + (cumul + fraction) * 2 * Math.PI;
                double x1 = DONUT_CX + DONUT_R * Math.cos(angle1);
                double y1 = DONUT_CY + DONUT_R * Math.sin(angle1);
                double x2 = DONUT_CX + DONUT_R * Math.cos(angle2);
                double y2 = DONUT_CY + DONUT_R * Math.sin(angle2);
                int grandArc = fraction > 0.5 ? 1 : 0;
                e.put("chemin", String.format(Locale.US,
                        "M %.2f %.2f A %.0f %.0f 0 %d 1 %.2f %.2f",
                        x1, y1, DONUT_R, DONUT_R, grandArc, x2, y2));
            }
            cumul += fraction;
        }
    }

    private String couleurStatut(String statut) {
        if ("En attente".equals(statut)) {
            return "#b45309";
        }
        if ("En cours".equals(statut)) {
            return "#2563eb";
        }
        if ("Terminé".equals(statut)) {
            return "#15803d";
        }
        return "#64748b";
    }

    private int pourcentage(BigDecimal valeur, BigDecimal maximum) {
        if (maximum == null || maximum.compareTo(BigDecimal.ZERO) <= 0) {
            return 0;
        }
        return valeur.multiply(BigDecimal.valueOf(100))
                .divide(maximum, 0, RoundingMode.HALF_UP)
                .intValue();
    }

    // Arrondit le maximum de l'axe à une valeur lisible (1, 2, 5 x 10^n).
    private BigDecimal arrondirMax(BigDecimal max) {
        if (max == null || max.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ONE;
        }
        double brut = max.doubleValue();
        double exposant = Math.floor(Math.log10(brut));
        double base = Math.pow(10, exposant);
        double fraction = brut / base;
        double belle;
        if (fraction <= 1) {
            belle = 1;
        } else if (fraction <= 2) {
            belle = 2;
        } else if (fraction <= 5) {
            belle = 5;
        } else {
            belle = 10;
        }
        return BigDecimal.valueOf(belle * base);
    }

    private String coord(double valeur) {
        return String.format(Locale.US, "%.2f", valeur);
    }

    private String capitaliser(String texte) {
        if (texte == null || texte.isEmpty()) {
            return texte;
        }
        return texte.substring(0, 1).toUpperCase(Locale.FRENCH) + texte.substring(1);
    }

    private String formaterMontant(BigDecimal valeur) {
        DecimalFormatSymbols symboles = DecimalFormatSymbols.getInstance(Locale.FRANCE);
        symboles.setGroupingSeparator(' ');
        DecimalFormat format = new DecimalFormat("#,##0.00", symboles);
        return format.format(valeur) + " €";
    }

    private String formaterCompact(BigDecimal valeur) {
        BigDecimal abs = valeur.abs();
        if (abs.compareTo(BigDecimal.valueOf(1_000_000)) >= 0) {
            return decimalCourt(valeur.divide(BigDecimal.valueOf(1_000_000), 1, RoundingMode.HALF_UP)) + " M€";
        }
        if (abs.compareTo(BigDecimal.valueOf(1_000)) >= 0) {
            return decimalCourt(valeur.divide(BigDecimal.valueOf(1_000), 1, RoundingMode.HALF_UP)) + " k€";
        }
        return decimalCourt(valeur.setScale(0, RoundingMode.HALF_UP)) + " €";
    }

    private String decimalCourt(BigDecimal valeur) {
        return valeur.stripTrailingZeros().toPlainString().replace('.', ',');
    }

    private String formaterAxe(BigDecimal valeur) {
        if (valeur.compareTo(BigDecimal.ZERO) == 0) {
            return "0";
        }
        if (valeur.abs().compareTo(BigDecimal.valueOf(1000)) >= 0) {
            BigDecimal milliers = valeur.divide(BigDecimal.valueOf(1000), 2, RoundingMode.HALF_UP);
            return decimalCourt(milliers) + " k€";
        }
        return decimalCourt(valeur.setScale(2, RoundingMode.HALF_UP)) + " €";
    }
}
