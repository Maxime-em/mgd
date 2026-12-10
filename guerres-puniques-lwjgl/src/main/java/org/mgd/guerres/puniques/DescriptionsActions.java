package org.mgd.guerres.puniques;

import org.mgd.guerres.puniques.coeur.objet.*;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.MessageFormat;
import java.util.Collection;
import java.util.List;
import java.util.Properties;
import java.util.stream.Collectors;

final class DescriptionsActions {
    private final Properties descriptions = new Properties();

    DescriptionsActions(Path fichier) throws IOException {
        try (BufferedReader lecteur = Files.newBufferedReader(fichier, StandardCharsets.UTF_8)) {
            descriptions.load(lecteur);
        }
        for (String cle : List.of("lancer.des",
                "attaquer",
                "embarquer",
                "deployer.armee",
                "deployer.transport",
                "ajouter.unite",
                "constitution",
                "force",
                "unites",
                "armees.embarquees",
                "types")) {
            String description = descriptions.getProperty(cle);
            if (description == null || description.isBlank()) {
                throw new IllegalArgumentException(MessageFormat.format("Description {0} absente ou vide dans {1}.", cle, fichier));
            }
            try {
                new MessageFormat(description);
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException(MessageFormat.format("Description {0} invalide dans {1}.", cle, fichier), e);
            }
        }
    }

    String lancerDes() {
        return texte("lancer.des");
    }

    String attaquer() {
        return texte("attaquer");
    }

    String embarquer() {
        return texte("embarquer");
    }

    String deployerArmee() {
        return texte("deployer.armee");
    }

    String deployerTransport() {
        return texte("deployer.transport");
    }

    String ajouterUnite(TypeUnite type) {
        return texte("ajouter.unite", type.getDesignation());
    }

    String constitution(TypeUnite type) {
        return texte("constitution", type.getConstitution());
    }

    String force(TypeUnite type) {
        return texte("force", type.getForce());
    }

    String force(Armee armee) {
        return texte("force", armee.getUnites().stream().mapToLong(unite -> unite.getType().getForce()).sum());
    }

    String unites(Armee armee, TypeUnite type) {
        return texte("unites", type.getLibelle(), armee.getUnites().stream().filter(unite -> unite.getType() == type).count());
    }

    String armeesEmbarquees(Transport transport) {
        return texte("armees.embarquees", transport.getArmees().size());
    }

    <T extends Type, O extends Tangible<T>> String types(Collection<T> types, Collection<O> objets) {
        return types.stream().map(type -> texte("types",
                        type.getLibelle(),
                        objets.stream().filter(objet -> objet.getType() == type).count(),
                        type.getMaximum()))
                .collect(Collectors.joining(", "));
    }

    private String texte(String cle, Object... arguments) {
        return MessageFormat.format(descriptions.getProperty(cle), arguments);
    }
}
