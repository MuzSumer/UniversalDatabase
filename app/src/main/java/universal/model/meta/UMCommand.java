package universal.model.meta;

/**
 * Commands transform a model
 */
public interface UMCommand {

    UMDiagram expo();

    void addModel(UMUniversalModel model);

    void removeModel(String id);
}
