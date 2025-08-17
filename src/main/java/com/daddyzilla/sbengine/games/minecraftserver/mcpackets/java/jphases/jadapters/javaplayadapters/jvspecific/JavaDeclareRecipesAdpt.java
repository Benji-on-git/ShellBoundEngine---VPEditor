package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaplayadapters.jvspecific;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacketAdapter;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jpackets.javaplaypackets.jvspecificpackets.JavaDeclareRecipesPacket;
import com.daddyzilla.sbengine.sbcore.services.sbtools.sbutils.VarIntUtils;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class JavaDeclareRecipesAdpt extends JavaPacketAdapter<JavaDeclareRecipesPacket> {

    public JavaDeclareRecipesAdpt() {
        super(new JavaDeclareRecipesPacket(new ArrayList<>()));
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        int recipeCount = VarIntUtils.readVarInt(in);
        List<JavaDeclareRecipesPacket.Recipe> recipes = new ArrayList<>();

        for (int i = 0; i < recipeCount; i++) {
            String type = in.readUTF();
            String identifier = in.readUTF();
            recipes.add(new JavaDeclareRecipesPacket.Recipe(type, identifier));
        }

        core.getRecipes().clear();
        core.getRecipes().addAll(recipes);
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        List<JavaDeclareRecipesPacket.Recipe> recipes = core.getRecipes();
        VarIntUtils.writeVarInt(out, recipes.size());

        for (JavaDeclareRecipesPacket.Recipe recipe : recipes) {
            out.writeUTF(recipe.getType());
            out.writeUTF(recipe.getIdentifier());
        }
    }
    
    @Override
    public void handle(UUID uuid) {
        // This packet is normally just sent from server → client
        System.out.println("Sent " + core.getRecipes().size() + " recipes to: " + uuid);
    }
}
