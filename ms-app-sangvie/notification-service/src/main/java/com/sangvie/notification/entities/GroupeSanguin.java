package com.sangvie.notification.entities;

import java.util.Arrays;
import java.util.List;

/** Les 8 groupes sanguins et les règles de compatibilité (globules rouges). */
public enum GroupeSanguin {
    O_NEG, O_POS, A_NEG, A_POS, B_NEG, B_POS, AB_NEG, AB_POS;

    /** Antigènes portés par le groupe : A, B et rhésus, codés sur 3 bits. */
    private int antigenes() {
        String n = name();
        int a = n.startsWith("A") ? 4 : 0;
        int b = n.startsWith("B") || n.startsWith("AB") ? 2 : 0;
        int rhesus = n.endsWith("POS") ? 1 : 0;
        return a | b | rhesus;
    }

    /** Un donneur est compatible s'il n'apporte aucun antigène inconnu du receveur. */
    public boolean peutDonnerA(GroupeSanguin receveur) {
        return (antigenes() & ~receveur.antigenes()) == 0;
    }

    /** Groupes que ce receveur peut recevoir. */
    public List<GroupeSanguin> donneursCompatibles() {
        return Arrays.stream(values()).filter(g -> g.peutDonnerA(this)).toList();
    }
}
