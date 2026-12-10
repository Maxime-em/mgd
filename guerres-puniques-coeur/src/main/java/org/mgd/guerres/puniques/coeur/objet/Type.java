package org.mgd.guerres.puniques.coeur.objet;

import org.jetbrains.annotations.NotNull;
import org.mgd.commun.Tabulable;
import org.mgd.jab.objet.Jo;

import java.util.Comparator;

@SuppressWarnings({"java:S2160", "java:S1210"})
public abstract class Type extends Jo implements Comparable<Type>, Tabulable {
    protected final Integer[] texture = new Integer[2];
    protected String nom;
    protected String libelle;
    protected String designation;
    protected Integer maximum;

    @Override
    public Integer ligne() {
        return texture[0];
    }

    @Override
    public void ligne(Integer ligne) {
        texture[0] = ligne;
    }

    @Override
    public Integer colonne() {
        return texture[1];
    }

    @Override
    public void colonne(Integer colonne) {
        texture[1] = colonne;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getLibelle() {
        return libelle;
    }

    public void setLibelle(String libelle) {
        this.libelle = libelle;
    }

    public String getDesignation() {
        return designation;
    }

    public void setDesignation(String designation) {
        this.designation = designation;
    }

    public Integer getMaximum() {
        return maximum;
    }

    public void setMaximum(Integer maximum) {
        if (maximum != null && maximum < 0) {
            throw new IllegalArgumentException("Le maximum doit être positif ou nul.");
        }
        this.maximum = maximum;
    }

    public boolean limiteAtteinte(long nombre) {
        if (nombre < 0) {
            throw new IllegalArgumentException("Le nombre d'éléments ne peut pas être négatif.");
        }
        return maximum != null && nombre >= maximum;
    }

    @Override
    public boolean idem(Object objet) {
        if (this == objet) return true;
        if (!(objet instanceof Type type)) return false;
        return nom.equals(type.nom);
    }

    @Override
    public int compareTo(@NotNull Type type) {
        return Comparator.comparing(Type::getNom).compare(this, type);
    }
}
