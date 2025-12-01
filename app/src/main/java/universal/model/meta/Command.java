package universal.model.meta;

/**
 * Commands transform a model
 */
public interface Command {

    Diagram expo();

    void addModel(UniversalModel model);

    void removeModel(String id);
}
