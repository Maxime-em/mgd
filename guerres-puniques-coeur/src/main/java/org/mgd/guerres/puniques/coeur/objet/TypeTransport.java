package org.mgd.guerres.puniques.coeur.objet;

import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;

@SuppressWarnings("java:S2160")
public class TypeTransport extends Type {
    private final Set<TypeRegion> praticables = new TreeSet<>();

    @Override
    public void setMaximum(Integer maximum) {
        super.setMaximum(Objects.requireNonNull(maximum, "Le maximum d'un type de transport est obligatoire."));
    }

    public Set<TypeRegion> getPraticables() {
        return praticables;
    }
}
