package io.kestros.cms.components.basic.core;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.kestros.cms.components.basic.api.KestrosBasicComponentElement;
import io.kestros.cms.componenttypes.api.exceptions.ComponentVariationRetrievalException;
import io.kestros.cms.componenttypes.api.models.ComponentVariation;
import io.kestros.cms.componenttypes.api.services.ComponentUiFrameworkViewRetrievalService;
import io.kestros.cms.componenttypes.api.services.ComponentVariationRetrievalService;
import io.kestros.cms.sitebuilding.api.models.BaseComponent;
import io.kestros.cms.sitebuilding.api.models.BaseContentPage;
import io.kestros.cms.sitebuilding.api.models.ComponentRequestContext;
import io.kestros.cms.uiframeworks.api.exceptions.InvalidThemeException;
import io.kestros.cms.uiframeworks.api.exceptions.ThemeRetrievalException;
import io.kestros.cms.uiframeworks.api.exceptions.UiFrameworkRetrievalException;
import io.kestros.cms.uiframeworks.api.models.UiFramework;
import io.kestros.commons.structuredslingmodels.exceptions.NoValidAncestorException;
import io.kestros.commons.structuredslingmodels.exceptions.ResourceNotFoundException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.Optional;
import org.apache.sling.models.annotations.injectorspecific.OSGiService;
import org.apache.sling.models.annotations.injectorspecific.Self;

@Model(adaptables = {SlingHttpServletRequest.class, Resource.class})
public abstract class BaseSlingModelDataSource extends BaseComponentElement {

  private static final String SYNTHETICS_ROOT = "/synthetics";

  private static final String PAGE_CONTENT = "/jcr:content";

  @Self
  @Optional
  private SlingHttpServletRequest slingHttpServletRequest;

  @Self
  @Optional
  private Resource resource;

  @OSGiService
  private ComponentVariationRetrievalService componentVariationRetrievalService;

  @OSGiService
  private ComponentUiFrameworkViewRetrievalService componentUiFrameworkViewRetrievalService;

  @Nullable
  public String getId() {
    return getResource().getValueMap().get("id", String.class);
  }

  @Nonnull
  public Boolean isSynthetic() {
    return Boolean.FALSE;
  }

  /**
   * Resource this data source was adapted from.
   *
   * @return Resource this data source was adapted from.
   * @throws IllegalStateException when the model was adapted from neither a Resource nor a
   *     request.
   */
  @Nonnull
  @SuppressFBWarnings(value = "WEM_WEAK_EXCEPTION_MESSAGING",
      justification = "Message kept word for word from the base branch: adding context changes "
          + "wording people see, which a cleanup card does not do (D-CMS-040). Follow-up #2589.")
  public Resource getResource() {
    if (resource == null && slingHttpServletRequest != null) {
      return slingHttpServletRequest.getResource();
    }
    if (resource == null) {
      throw new IllegalStateException(
          "Unable to resolve Resource: model was adapted from neither a Resource nor a request.");
    }
    return resource;
  }

  @Nullable
  public SlingHttpServletRequest getRequest() {
    return slingHttpServletRequest;
  }

  /**
   * Page the component is being rendered on, or the page that contains it.
   *
   * @return Page the component is being rendered on, or null when neither can be resolved.
   */
  @JsonIgnore
  @Nullable
  public BaseContentPage getCurrentOrContainingPage() {
    BaseContentPage currentPage = null;
    if (slingHttpServletRequest != null) {
      ComponentRequestContext componentRequestContext =
          slingHttpServletRequest.adaptTo(ComponentRequestContext.class);
      if (componentRequestContext != null) {
        currentPage = componentRequestContext.getCurrentPage();
      }
    }
    if (currentPage == null) {
      try {
        BaseComponent component = getAuthoredResource().adaptTo(BaseComponent.class);
        if (component != null) {
          currentPage = component.getContainingPage();
        }
      } catch (NoValidAncestorException exception) {
        return null;
      }
    }
    return currentPage;
  }

  /**
   * This data source's Resource, or, for an element built by another data source, the content of
   * the page that element was built for.
   *
   * <p>A built element lives under {@code /synthetics}, where no page can be found above it. On a
   * dynamic page the address is no page either, so without this the element has no page at all.
   *
   * @return Resource to look for the containing page from.
   */
  @Nonnull
  private Resource getAuthoredResource() {
    final Resource ownResource = getResource();
    final String path = ownResource.getPath();
    final int contentIndex = path.indexOf(PAGE_CONTENT);
    if (!path.startsWith(SYNTHETICS_ROOT + "/") || contentIndex < 0) {
      return ownResource;
    }
    final Resource pageContent = ownResource.getResourceResolver().getResource(
        path.substring(SYNTHETICS_ROOT.length(), contentIndex + PAGE_CONTENT.length()));
    return pageContent == null ? ownResource : pageContent;
  }


  @Nonnull
  public ResourceResolver getResourceResolver() {
    return getResource().getResourceResolver();
  }

  /**
   * Path of the containing Resource.
   *
   * @return Path of the containing Resource.
   * @throws IllegalStateException when the Resource has no parent.
   */
  @Nonnull
  public String getParentPath() {
    Resource ownResource = getResource();
    Resource parent = ownResource.getParent();
    if (parent == null) {
      throw new IllegalStateException(
          String.format("Resource %s has no parent.", ownResource.getPath()));
    }
    return parent.getPath();
  }

  @Nonnull
  public List<ComponentVariation> getVariations() {
    // TODO verify this.
    List<Map<String, Object>> variationsMapList = getResource().getValueMap()
        .get("variations", new ArrayList<>());
    if (!variationsMapList.isEmpty()) {
      List<ComponentVariation> variations = new ArrayList<>();
      for (Map<String, Object> variationMap : variationsMapList) {
        String path = (String) variationMap.get("path");
        Resource variationResource = getResourceResolver().getResource(path);
        if (variationResource == null) {
          continue;
        }
        try {
          ComponentVariation variation
              = getComponentVariationRetrievalService().getComponentVariation(path,
              getResourceResolver());
          variations.add(variation);
        } catch (ComponentVariationRetrievalException e) {
          continue;
        }

      }
      return variations;
    }
    BaseComponent component = getResource().adaptTo(BaseComponent.class);
    if (component == null) {
      return new ArrayList<>();
    }
    return component.getAppliedVariations();
  }

  @Nonnull
  public String getLayout() {
    return getResource().getValueMap().get("layout", "default");
  }


  @Nullable
  @Override
  public String getForcedResourceName() {
    return getResource().getName();
  }

  /**
   * UiFramework the current or containing page is themed with.
   *
   * @return UiFramework the current or containing page is themed with.
   * @throws IllegalStateException when no current or containing page can be resolved.
   * @throws ResourceNotFoundException when the page's Theme cannot be retrieved.
   * @throws InvalidThemeException when the page's Theme is not valid.
   * @throws UiFrameworkRetrievalException when the Theme's UiFramework cannot be retrieved.
   * @throws ThemeRetrievalException when the page's Theme cannot be retrieved.
   */
  @Nonnull
  @SuppressFBWarnings(value = "WEM_WEAK_EXCEPTION_MESSAGING",
      justification = "Message kept word for word from the base branch: adding context changes "
          + "wording people see, which a cleanup card does not do (D-CMS-040). Follow-up #2589.")
  public UiFramework getUiFramework() throws ResourceNotFoundException, InvalidThemeException,
      UiFrameworkRetrievalException, ThemeRetrievalException {
    BaseContentPage page = getCurrentOrContainingPage();
    if (page == null) {
      throw new IllegalStateException(
          "Unable to resolve a current or containing page to read the UiFramework from.");
    }
    return page.getTheme().getUiFramework();
  }

  @Nonnull
  public ComponentVariationRetrievalService getComponentVariationRetrievalService() {
    return componentVariationRetrievalService;
  }

  @Nonnull
  public ComponentUiFrameworkViewRetrievalService getComponentUiFrameworkViewRetrievalService() {
    return componentUiFrameworkViewRetrievalService;
  }

}