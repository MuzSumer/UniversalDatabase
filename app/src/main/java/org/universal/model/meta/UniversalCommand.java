package org.universal.model.meta;

/**
 * Commands transform a model
 */
public interface UniversalCommand {

    UniversalDiagram expo();

    void addModel(UniversalModel model);

    void removeModel(String id);
}
