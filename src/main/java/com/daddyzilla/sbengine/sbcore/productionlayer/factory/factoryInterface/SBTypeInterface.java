package com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface;

import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.SBJsonElementLogic;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.Map;

public interface SBTypeInterface<T> {
    String getName();

    T read(DataInputStream in, Map<String, Object> args) throws IOException;

    void write(DataOutputStream out, T value, Map<String, Object> args) throws IOException;

    T parse(Object input, Map<String, Object> args);

    Class<T> getTypeClass();

    // New methods for JSON support:
    
    /**
     * Serialize the value to an SBJsonElementLogic representation.
     */
    SBJsonElementLogic toJson(T value);

    /**
     * Deserialize the value from an SBJsonElementLogic representation.
     */
    T fromJson(SBJsonElementLogic jsonElement);
}
