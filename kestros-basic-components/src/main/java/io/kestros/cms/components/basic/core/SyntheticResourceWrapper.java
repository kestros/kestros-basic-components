package io.kestros.cms.components.basic.core;

import java.util.Iterator;
import java.util.Map;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceWrapper;
import org.apache.sling.api.resource.SyntheticResource;
import org.apache.sling.api.resource.ValueMap;

/**
 * ResourceWrapper that allows for synthetic children to be added to the wrapped Resource.
 */
public class SyntheticResourceWrapper extends ResourceWrapper {

  private final Map<String, Resource> children;

  /**
   * SyntheticResourceWrapper Constructor.
   *
   * @param wrapped Wrapped Resource.
   * @param children Map of synthetic children to add to the wrapped Resource.
   */
  public SyntheticResourceWrapper(Resource wrapped, Map<String, Resource> children) {
    super(wrapped);
    this.children = children;
  }

  @Nullable
  @Override
  public Resource getChild(@Nullable String name) {
    Resource child = children.get(name);
    return child != null ? child : super.getChild(name);
  }

  @Nonnull
  @Override
  public Iterator<Resource> listChildren() {
    return children.values().iterator();
  }

  @Nonnull
  @Override
  public Iterable<Resource> getChildren() {
    return children.values();
  }

  /**
   * Adapts this Resource with its synthetic children. ResourceWrapper adapts the wrapped Resource
   * instead, which knows nothing of them, so a model read back from a synthetic row or cell had
   * lost everything inside it (#2761).
   *
   * @param type Type to adapt to.
   * @return The adapted object, or null.
   */
  @Nullable
  @Override
  public <A> A adaptTo(@Nonnull final Class<A> type) {
    final A adapted = new AdaptableView(this).adaptTo(type);
    return adapted != null ? adapted : super.adaptTo(type);
  }

  /**
   * The wrapper as a Resource that adapts itself. A ResourceWrapper cannot: it hands adaptTo to
   * what it wraps.
   */
  private static final class AdaptableView extends SyntheticResource {

    private final SyntheticResourceWrapper wrapper;

    AdaptableView(@Nonnull final SyntheticResourceWrapper wrapper) {
      super(wrapper.getResourceResolver(), wrapper.getResourceMetadata(),
          wrapper.getResourceType());
      this.wrapper = wrapper;
    }

    @Nonnull
    @Override
    public ValueMap getValueMap() {
      return wrapper.getValueMap();
    }

    @Nullable
    @Override
    public String getResourceSuperType() {
      return wrapper.getResourceSuperType();
    }

    @Nullable
    @Override
    public Resource getChild(@Nullable final String name) {
      return wrapper.getChild(name);
    }

    @Nonnull
    @Override
    public Iterator<Resource> listChildren() {
      return wrapper.listChildren();
    }

    @Nonnull
    @Override
    public Iterable<Resource> getChildren() {
      return wrapper.getChildren();
    }

    @Override
    public boolean hasChildren() {
      return wrapper.hasChildren();
    }
  }
}
