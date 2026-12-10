package org.mgd.guerres.puniques;

import org.commonmark.ext.gfm.tables.TableBlock;
import org.commonmark.ext.gfm.tables.TablesExtension;
import org.commonmark.node.*;
import org.commonmark.parser.Parser;
import org.commonmark.renderer.text.TextContentRenderer;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

final class DocumentRegles {
    private final Parser analyseur = Parser.builder().extensions(List.of(TablesExtension.create())).build();
    private final TextContentRenderer texte = TextContentRenderer.builder().extensions(List.of(TablesExtension.create())).build();

    List<Bloc> lire(Path fichier) throws IOException {
        List<Bloc> resultat = new ArrayList<>();
        ajouterBlocs(analyseur.parse(Files.readString(fichier, StandardCharsets.UTF_8)), resultat, 0);
        return List.copyOf(resultat);
    }

    private void ajouterBlocs(Node parent, List<Bloc> resultat, int retrait) {
        for (Node noeud = parent.getFirstChild(); noeud != null; noeud = noeud.getNext()) {
            ajouterBloc(noeud, resultat, retrait);
        }
    }

    private void ajouterBloc(Node noeud, List<Bloc> resultat, int retrait) {
        switch (noeud) {
            case Heading titre -> resultat.add(new Bloc(texte.render(titre).strip(), titre.getLevel(), retrait));
            case Paragraph paragraphe -> resultat.add(new Bloc(texte.render(paragraphe).strip(), 0, retrait));
            case TableBlock tableau -> ajouterTableau(tableau, resultat, retrait);
            case BulletList _, OrderedList _ -> ajouterListe(noeud, resultat, retrait);
            case ThematicBreak _ -> {
                // Séparateur sans contenu à afficher
            }
            default -> ajouterAutreBloc(noeud, resultat, retrait);
        }
    }

    private void ajouterListe(Node liste, List<Bloc> resultat, int retrait) {
        int numero = liste instanceof OrderedList ordonnee && ordonnee.getMarkerStartNumber() != null
                ? ordonnee.getMarkerStartNumber() : 1;
        for (Node element = liste.getFirstChild(); element != null; element = element.getNext()) {
            List<Bloc> contenu = new ArrayList<>();
            ajouterBlocs(element, contenu, retrait + 1);
            if (!contenu.isEmpty()) {
                Bloc premier = contenu.getFirst();
                String marqueur = liste instanceof OrderedList ? numero++ + ". " : "• ";
                contenu.set(0, new Bloc(marqueur + premier.texte(), premier.niveau(), premier.retrait()));
                resultat.addAll(contenu);
            }
        }
    }

    private void ajouterAutreBloc(Node noeud, List<Bloc> resultat, int retrait) {
        if (noeud.getFirstChild() != null) {
            ajouterBlocs(noeud, resultat, retrait);
        } else {
            String contenu = texte.render(noeud).strip();
            if (!contenu.isEmpty()) {
                resultat.add(new Bloc(contenu, 0, retrait));
            }
        }
    }

    private void ajouterTableau(TableBlock tableau, List<Bloc> resultat, int retrait) {
        List<String> entetes = new ArrayList<>();
        for (Node section = tableau.getFirstChild(); section != null; section = section.getNext()) {
            ajouterSectionTableau(section, entetes, resultat, retrait);
        }
    }

    private void ajouterSectionTableau(Node section, List<String> entetes, List<Bloc> resultat, int retrait) {
        for (Node ligne = section.getFirstChild(); ligne != null; ligne = ligne.getNext()) {
            List<String> cellules = lireCellules(ligne);
            if (entetes.isEmpty()) {
                entetes.addAll(cellules);
            } else {
                ajouterLigneTableau(cellules, entetes, resultat, retrait);
            }
        }
    }

    private List<String> lireCellules(Node ligne) {
        List<String> cellules = new ArrayList<>();
        for (Node cellule = ligne.getFirstChild(); cellule != null; cellule = cellule.getNext()) {
            String contenu = texte.render(cellule).strip();
            if (cellule.getNext() != null && contenu.endsWith("|")) {
                contenu = contenu.substring(0, contenu.length() - 1).stripTrailing();
            }
            cellules.add(contenu);
        }
        return cellules;
    }

    private void ajouterLigneTableau(List<String> cellules, List<String> entetes, List<Bloc> resultat, int retrait) {
        List<String> valeurs = new ArrayList<>();
        for (int index = 0; index < cellules.size(); index++) {
            valeurs.add((index < entetes.size() ? entetes.get(index) + " : " : "") + cellules.get(index));
        }
        resultat.add(new Bloc(String.join("  •  ", valeurs), 0, retrait + 1));
    }

    record Bloc(String texte, int niveau, int retrait) {
    }
}
