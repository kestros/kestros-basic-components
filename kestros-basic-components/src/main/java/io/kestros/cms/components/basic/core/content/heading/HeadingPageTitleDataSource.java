package io.kestros.cms.components.basic.core.content.heading;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import io.kestros.cms.components.basic.core.LogUtils;
import io.kestros.cms.sitebuilding.api.models.BaseComponent;
import io.kestros.cms.sitebuilding.api.models.BaseContentPage;
import io.kestros.cms.sitebuilding.api.models.ComponentRequestContext;
import io.kestros.commons.structuredslingmodels.exceptions.ModelAdaptionException;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.Optional;
import org.apache.sling.models.annotations.injectorspecific.Self;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Model(adaptables = {SlingHttpServletRequest.class, Resource.class})
public class HeadingPageTitleDataSource extends HeadingStaticDataSource {
  private static final Logger LOG = LoggerFactory.getLogger(HeadingPageTitleDataSource.class);

  @Self
  @Optional
  private SlingHttpServletRequest request;

  /**
   * Page whose title this heading renders.
   *
   * <p>The request is injected as Optional and both adaptTo calls return null for a resource with
   * no adapter, so each step is guarded.
   *
   * @return The current or containing page, or null when none can be resolved.
   */
  @Nullable
  @SuppressFBWarnings(value = "WEM_WEAK_EXCEPTION_MESSAGING",
      justification = "Message kept word for word from the base branch: adding context changes "
          + "wording people see, which a cleanup card does not do (D-CMS-040). Follow-up #2589.")
  BaseContentPage getPage() {
    if (request == null) {
      if (isOverrideInheritedTitle()) {
        throw new IllegalStateException(
                "SlingHttpServletRequest is required to override inherited title.");
      }
      return null;
    }
    try {
      if (isOverrideInheritedTitle()) {
        final ComponentRequestContext requestContext =
                request.adaptTo(ComponentRequestContext.class);
        return requestContext != null ? requestContext.getCurrentPage() : null;
      }
      final BaseComponent component = request.getResource().adaptTo(BaseComponent.class);
      return component != null ? component.getContainingPage() : null;
    } catch (ModelAdaptionException e) {
      LOG.warn("Unable to find text for page title component {}. {}.",
              LogUtils.forLog(getResource().getPath()), LogUtils.forLog(e.getMessage()));
      return null;
    }
  }

  @Nullable
  @Override
  public String getHeadingText() {
    // getPage has always been able to return null, and this dereferenced it unguarded, so a
    // heading that could not resolve its page threw NullPointerException out of the render.
    final BaseContentPage currentPage = getPage();
    return currentPage != null ? currentPage.getDisplayTitle() : null;
  }

  @Nonnull
  public Boolean isOverrideInheritedTitle() {
    return getResource().getValueMap().get("overrideInheritedTitle", Boolean.FALSE);
  }
}
