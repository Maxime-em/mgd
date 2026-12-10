package org.mgd.guerres.puniques.jeu;

public enum CoutAction {
    DEPLOIEMENT(0),
    DEPLACEMENT(1),
    EMBARQUEMENT(1),
    DEBARQUEMENT(1);

    private final int pointsAction;

    CoutAction(int pointsAction) {
        this.pointsAction = pointsAction;
    }

    public int getPointsAction() {
        return pointsAction;
    }
}
