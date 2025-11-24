package com.renanrossi.mtgcounter;

import java.util.ArrayList;
import java.util.Iterator;


public class CardSerializer {


    public CardSerializer() {

    }

    public static String serializeNames(MtgCard card) {
        String names = "";

        if (card.getNames() != null) {
            for (String s : card.getNames()) {
                names += (s + ";");
            }
        }
        return names;

    }

    public static String[] deSerializeNames(String names) {
        ArrayList<String> namesList = new ArrayList<String>();
        String name = "";
        for (char c : names.toCharArray()) {
            if (c != ';') {
                name += c;
            } else {
                namesList.add(name);
                name = "";
            }
        }
        String[] namesArray = new String[namesList.size()];

        return namesList.toArray(namesArray);
    }

    public static String serializeColors(MtgCard card) {
        String colors = "";
        if (card.getColors() != null) {
            for (String s : card.getColors()) {
                colors += (s + ";");
            }
        }
        return colors;
    }

    public static String[] deSerializeColors(String colors) {
        ArrayList<String> colorsList = new ArrayList<String>();
        String color = "";
        for (char c : colors.toCharArray()) {
            if (c != ';') {
                color += c;
            } else {
                colorsList.add(color);
                color = "";
            }
        }
        String[] namesArray = new String[colorsList.size()];

        return colorsList.toArray(namesArray);
    }

    public static String serializeColorIdentity(MtgCard card) {
        String colors = "";
        if (card.getColorIdentity() != null) {
            for (String s : card.getColorIdentity()) {
                colors += (s + ";");
            }
        }
        return colors;
    }

    public static String[] deSerializeColorIdentity(String colors) {
        ArrayList<String> colorsList = new ArrayList<String>();
        String color = "";
        for (char c : colors.toCharArray()) {
            if (c != ';') {
                color += c;
            } else {
                colorsList.add(color);
                color = "";
            }
        }
        String[] namesArray = new String[colorsList.size()];

        return colorsList.toArray(namesArray);
    }

    public static String serializeSuperTypes(MtgCard card) {
        String superTypes = "";
        if (card.getSupertypes() != null) {
            for (String s : card.getSupertypes()) {
                superTypes += (s + ";");
            }
        }
        return superTypes;
    }

    public static String[] deSerializeSuperTypes(String superTypes) {
        ArrayList<String> superTypesList = new ArrayList<String>();
        String supertype = "";
        for (char c : superTypes.toCharArray()) {
            if (c != ';') {
                supertype += c;
            } else {
                superTypesList.add(supertype);
                supertype = "";
            }
        }
        String[] typesArray = new String[superTypesList.size()];

        return superTypesList.toArray(typesArray);
    }

    public static String serializeTypes(MtgCard card) {
        String types = "";
        if (card.getTypes() != null) {
            for (String s : card.getTypes()) {
                types += (s + ";");
            }
        }
        return types;
    }

    public static String[] deSerializeTypes(String types) {
        ArrayList<String> typesList = new ArrayList<String>();
        String type = "";
        for (char c : types.toCharArray()) {
            if (c != ';') {
                type += c;
            } else {
                typesList.add(type);
                type = "";
            }
        }
        String[] typesArray = new String[typesList.size()];

        return typesList.toArray(typesArray);
    }

    public static String serializeSubTypes(MtgCard card) {
        String subTypes = "";
        if (card.getSubtypes() != null) {
            for (String s : card.getSubtypes()) {
                subTypes += (s + ";");
            }
        }
        return subTypes;
    }

    public static String[] deSerializeSubTypes(String subtypes) {
        ArrayList<String> subTypesList = new ArrayList<String>();
        String subType = "";
        for (char c : subtypes.toCharArray()) {
            if (c != ';') {
                subType += c;
            } else {
                subTypesList.add(subType);
                subType = "";
            }
        }
        String[] subTypesArray = new String[subTypesList.size()];

        return subTypesList.toArray(subTypesArray);
    }

    public static String serializePrintings(MtgCard card) {
        String printings = "";
        if (card.getPrintings() != null) {
            for (String s : card.getPrintings()) {
                printings += (s + ";");
            }
        }
        return printings;
    }

    public static String[] deSerializePrintings(String printings) {
        ArrayList<String> printingsList = new ArrayList<String>();
        String printing = "";
        for (char c : printings.toCharArray()) {
            if (c != ';') {
                printing += c;
            } else {
                printingsList.add(printing);
                printing = "";
            }
        }
        String[] printingsArray = new String[printingsList.size()];

        return printingsList.toArray(printingsArray);
    }

    public static String serializeVariarions(MtgCard card) {
        String variations = "";
        if (card.getVariations() != null) {
            for (String v : card.getVariations()) {
                variations += (v + ";");
            }
        }
        return variations;
    }

    public static int[] deSerializeVariations(String variations) {
        ArrayList<Integer> variationsList = new ArrayList<Integer>();
        String variation = "";
        for (char c : variations.toCharArray()) {
            if (c != ';') {
                variation += c;
            } else {
                variationsList.add(Integer.parseInt(variation));
                variation = "";
            }
        }
        int[] variationsArray = new int[variationsList.size()];

        Iterator<Integer> iterator = variationsList.iterator();
        for (int i = 0; i < variationsArray.length; i++) {
            variationsArray[i] = iterator.next().intValue();
        }

        return variationsArray;
    }

    public static String serializeLegalities(MtgCard card) {
        String legalities = "";
        if (card.getLegalities() != null) {
            for (Legality l : card.getLegalities()) {
                legalities += (l.getFormat() + ":" + l.getLegality() + ";");
            }
        }
        return legalities;
    }

    public static Legality[] deSerializeLegalities(String legalities) {

        ArrayList<Legality> legalitiesList = new ArrayList<Legality>();
        String legality = "";
        Legality aux = new Legality();

        for (char c : legalities.toCharArray()) {
            if (c == ':') {
                aux.setFormat(legality);
                legality = "";
            } else if (c == ';') {
                aux.setLegality(legality);
                legality = "";
                legalitiesList.add(aux);
                aux = new Legality();
            } else {
                legality += c;
            }

        }

        Legality[] legalitiesArray = new Legality[legalitiesList.size()];

        return legalitiesList.toArray(legalitiesArray);
    }




}
