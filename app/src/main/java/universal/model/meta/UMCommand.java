package universal.model.meta;

/**
 * Commands transform a model
 */
public interface UMCommand {

    UMDiagram expo();

    void addModel(UniversalModel model);

    void removeModel(String id);
}
