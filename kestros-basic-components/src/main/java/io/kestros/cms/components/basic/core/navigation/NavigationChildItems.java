package io.kestros.cms.components.basic.core.navigation;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.factory.InvalidAdaptableException;
import org.apache.sling.models.factory.MissingElementsException;
import org.apache.sling.models.factory.ModelClassException;
import org.apache.sling.models.factory.ModelFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Reads a navigation item's sub-items from its child resources.
 */
public final class NavigationChildItems {

  private static final Logger LOG = LoggerFactory.getLogger(NavigationChildItems.class);

  private NavigationChildItems() {
  }

  /**
   * The child resources of the given type, each as a model of the given class. Children of any
   * other type are ignored.
   *
   * <p>The model is created from the child resource itself, not through {@code adaptTo}: a
   * synthetic child (a Lorem item) is a resource wrapper that holds its own sub-items, and
   * {@code adaptTo} on a wrapper adapts the wrapped resource, which has none. Keeping the wrapper
   * lets each level render the level below it.</p>
   *
   * <p>A child whose model cannot be created is skipped with a warning naming its path.</p>
   *
   * @param parent Resource whose children are read.
   * @param resourceType Resource type a child must have.
   * @param modelClass Model class each child becomes.
   * @param modelFactory Sling Models factory, or null to fall back to {@code adaptTo}.
   * @param <T> Model type.
   * @return The children of the given type, in order.
   */
  @Nonnull
  public static <T> List<T> of(@Nonnull final Resource parent, @Nonnull final String resourceType,
      @Nonnull final Class<T> modelClass, @Nullable final ModelFactory modelFactory) {
    List<T> items = new ArrayList<>();
    for (Resource child : parent.getChildren()) {
      if (!child.isResourceType(resourceType)) {
        continue;
      }
      T item = toModel(child, modelClass, modelFactory);
      if (item != null) {
        items.add(item);
      }
    }
    return items;
  }

  @Nullable
  private static <T> T toModel(@Nonnull final Resource child, @Nonnull final Class<T> modelClass,
      @Nullable final ModelFactory modelFactory) {
    if (modelFactory == null) {
      T item = child.adaptTo(modelClass);
      if (item == null) {
        LOG.warn("Skipping navigation sub-item {}: it could not be adapted to {}.",
            child.getPath(), modelClass.getSimpleName());
      }
      return item;
    }
    try {
      return modelFactory.createModel(child, modelClass);
    } catch (MissingElementsException | InvalidAdaptableException | ModelClassException e) {
      LOG.warn("Skipping navigation sub-item {}: its {} model could not be created. {}: {}",
          child.getPath(), modelClass.getSimpleName(), e.getClass().getSimpleName(),
          e.getMessage());
      return null;
    }
  }
}
