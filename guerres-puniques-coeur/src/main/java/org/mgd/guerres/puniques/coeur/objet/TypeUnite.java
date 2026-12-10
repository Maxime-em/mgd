package org.mgd.guerres.puniques.coeur.objet;

import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;

@SuppressWarnings("java:S2160")
public class TypeUnite extends Type {
    private final Set<TypeRegion> praticables = new TreeSet<>();
    private Integer constitution;
    private Integer force;
    private Integer coutAffectation;
    private String typeUniteRequis;

    @Override
    public void setMaximum(Integer maximum) {
        super.setMaximum(Objects.requireNonNull(maximum, "Le maximum d'un type d'unité est obligatoire."));
    }

    public Set<TypeRegion> getPraticables() {
        return praticables;
    }

    public Integer getConstitution() {
        return constitution;
    }

    public void setConstitution(Integer constitution) {
        this.constitution = constitution;
    }

    public Integer getForce() {
        return force;
    }

    public void setForce(Integer force) {
        this.force = force;
    }

    public Integer getCoutAffectation() {
        return coutAffectation;
    }

    public void setCoutAffectation(Integer coutAffectation) {
        if (coutAffectation == null || coutAffectation < 0) {
            throw new IllegalArgumentException("Le coût d'affectation doit être un nombre positif ou nul.");
        }
        this.coutAffectation = coutAffectation;
    }

    public String getTypeUniteRequis() {
        return typeUniteRequis;
    }

    public void setTypeUniteRequis(String typeUniteRequis) {
        this.typeUniteRequis = typeUniteRequis;
    }
}
