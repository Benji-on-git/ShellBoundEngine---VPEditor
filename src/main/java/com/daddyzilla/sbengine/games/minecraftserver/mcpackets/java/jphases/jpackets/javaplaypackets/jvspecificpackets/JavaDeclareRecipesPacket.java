package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jpackets.javaplaypackets.jvspecificpackets;

import java.util.List;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacket;

public class JavaDeclareRecipesPacket implements JavaPacket {

    public static class Recipe {
        private final String type;
        private final String identifier;

        public Recipe(String type, String identifier) {
            this.type = type;
            this.identifier = identifier;
        }

        public String getType() {
            return type;
        }

        public String getIdentifier() {
            return identifier;
        }
    }

    private final List<Recipe> recipes;

    public JavaDeclareRecipesPacket(List<Recipe> recipes) {
        this.recipes = recipes;
    }

    public List<Recipe> getRecipes() {
        return recipes;
    }
}
