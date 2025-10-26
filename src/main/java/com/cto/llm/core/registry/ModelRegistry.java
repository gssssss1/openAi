package com.cto.llm.core.registry;

import java.util.List;
import java.util.Optional;

import com.cto.llm.core.model.Model;
import com.cto.llm.core.model.request.ModelRequest;

public interface ModelRegistry {

    void register(String name, Model<?, ?> model);

    void register(String name, Model<?, ?> model, ModelRegistration registration);

    Optional<Model<?, ?>> get(String name);

    void unregister(String name);

    List<String> listModels();

    Optional<Model<?, ?>> route(ModelRequest request);
}
