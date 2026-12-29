package io.kestros.cms.components.basic.core;

import io.kestros.cms.components.basic.api.KestrosBasicComponentElement;
import io.kestros.cms.components.basic.api.KestrosContainerElement;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nonnull;
import org.apache.sling.api.resource.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Base Sling Model Data Source for Kestros Container Elements.
 */
public abstract class BaseContainerSlingModelDataSource extends BaseSlingModelDataSource
    implements KestrosContainerElement {

  private static final Logger LOG = LoggerFactory.getLogger(
      BaseContainerSlingModelDataSource.class);

  @Nonnull
  @Override
  public List<Resource> getChildren() {
    List<Resource> children = new java.util.ArrayList<>();
    for (KestrosBasicComponentElement element : getChildElements()) {
      if (element.isSynthetic()) {
        children.add(element.toSyntheticResource(getResourceResolver(), getPath()));
      } else {
        children.add(element.getResource());
      }
    }
    return children;
  }

  /**
   * The child resources of the given type, or of a type that extends it, each as a model of the
   * given class. Children of any other type are ignored.
   *
   * <p>A child that cannot be adapted to the class is skipped with a warning naming its path.</p>
   *
   * @param resourceType Resource type a child must have.
   * @param clazz Model class each child becomes.
   * @param <T> Model type.
   * @return The children of the given type, in order.
   */
  public <T extends KestrosBasicComponentElement> List<T> getChildrenAsType(String resourceType, Class<T> clazz) {
    List<T> items = new ArrayList<>();
    for (Resource childResource : getResource().getChildren()) {
      if(childResource.isResourceType(resourceType) == false) {
        continue;
      }
      T item = childResource.adaptTo(clazz);
      if (item == null) {
        LOG.warn("Skipping child {}: it could not be adapted to {}.", childResource.getPath(),
            clazz.getSimpleName());
        continue;
      }
      items.add(item);
    }
    return new ArrayList<>(items);
  }

  public <T extends KestrosBasicComponentElement> List<T> getChildrenOfType(Class<T> clazz) {
    List<T> children = new java.util.ArrayList<>();
    for (KestrosBasicComponentElement element : getChildElements()) {
      if (clazz.isInstance(element)) {
        children.add(clazz.cast(element));
      }
    }
    return children;
  }

}
