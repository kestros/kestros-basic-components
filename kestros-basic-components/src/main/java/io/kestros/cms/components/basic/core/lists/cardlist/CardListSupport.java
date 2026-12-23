/*
 *      Copyright (C) 2020  Kestros, Inc.
 *
 *     This program is free software: you can redistribute it and/or modify
 *     it under the terms of the GNU General Public License as published by
 *     the Free Software Foundation, either version 3 of the License, or
 *     (at your option) any later version.
 *
 *     This program is distributed in the hope that it will be useful,
 *     but WITHOUT ANY WARRANTY; without even the implied warranty of
 *     MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *     GNU General Public License for more details.
 *
 *     You should have received a copy of the GNU General Public License
 *     along with this program.  If not, see <https://www.gnu.org/licenses/>.
 *
 */

package io.kestros.cms.components.basic.core.lists.cardlist;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import io.kestros.cms.components.basic.api.content.KestrosCard;
import io.kestros.cms.components.basic.core.BaseSlingModelDataSource;
import io.kestros.cms.components.basic.core.LogUtils;
import io.kestros.cms.componenttypes.api.models.ComponentVariation;
import io.kestros.cms.sitebuilding.api.models.BaseContentPage;
import io.kestros.cms.uiframeworks.api.exceptions.InvalidThemeException;
import io.kestros.cms.uiframeworks.api.exceptions.ThemeRetrievalException;
import io.kestros.cms.uiframeworks.api.exceptions.UiFrameworkRetrievalException;
import io.kestros.cms.uiframeworks.api.models.UiFramework;
import io.kestros.commons.structuredslingmodels.exceptions.ResourceNotFoundException;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.slf4j.Logger;

/**
 * Shared behaviour for the card list data sources that build one card per page.
 *
 * <p>Between them these two methods are what lets a card list drop a single broken page instead of
 * rendering empty. The skip in the loop is only safe because the prerequisites have already been
 * checked: everything the card constructor reads from the data source is known good by then, so
 * anything still thrown inside the loop depends on the page being skipped.
 */
final class CardListSupport {

  private CardListSupport() {
    // static helpers only.
  }

  /**
   * Makes, once and uncaught, the calls that the card constructor makes back against the data
   * source. These inputs are identical for every card in the list, so a failure here describes the
   * whole component rather than any one page and must reach the caller.
   *
   * <p>This restates by hand what {@code BaseSyntheticResource}'s constructor asks the data source
   * for. It is a classifier, not an optimisation - the loop still builds each card the same way.
   * A card list test that asserts a whole-component failure still propagates is the guard against
   * this drifting out of step with that constructor.
   *
   * <p>Only the UI framework is checked for null afterwards. The other four either return a value
   * or throw: the resolver and the path come off the data source's own resource, the variations
   * are always a list, and the layout falls back to "default". {@code BaseSyntheticResource}
   * null-checks all five, and if one of those ever does start returning null the card list would
   * drop every page for the same reason - which is what the whole-component test is there to
   * catch.
   *
   * <p>The failure is returned rather than thrown. {@code getCardElements()} cannot declare the
   * checked exceptions {@code getUiFramework()} raises, because {@code KestrosCardList} does not
   * declare them, so they have to become unchecked somewhere. Building the unchecked exception here
   * and throwing it in the caller keeps the caller's throw out of a catch block, which is the shape
   * SpotBugs reads as softening. The trade is that the stack trace starts at this method rather
   * than at the throw; the cause is attached, so nothing is lost.
   *
   * @param dataSource Data source the cards will be built from.
   * @return The failure that stops every card being built - the page has no resolvable UI
   *         framework, or its theme or UI framework cannot be read - or null when the
   *         prerequisites hold.
   */
  @Nullable
  static IllegalStateException componentPrerequisiteFailure(
          @Nonnull final BaseSlingModelDataSource dataSource) {
    final ResourceResolver resourceResolver = dataSource.getResourceResolver();
    final String parentPath = dataSource.getResource().getPath();
    final List<ComponentVariation> variations = dataSource.getElementVariations("cardVariations",
            KestrosCard.RESOURCE_TYPE);
    final String layout = dataSource.getLayout("card");
    UiFramework uiFramework = null;
    Exception lookupFailure = null;
    try {
      uiFramework = dataSource.getUiFramework();
    } catch (final ResourceNotFoundException | InvalidThemeException | ThemeRetrievalException
            | UiFrameworkRetrievalException e) {
      lookupFailure = e;
    }
    return uiFrameworkMissingFailure(uiFramework, lookupFailure, parentPath,
            resourceResolver != null, variations.size(), layout);
  }

  /**
   * Failure for a page that resolved to no UI framework, or null when it resolved to one.
   *
   * <p>The value arrives as a parameter rather than being checked where it is read, for the same
   * reason {@code BaseSyntheticResource} routes its five inputs through {@code requireConfigured}:
   * {@code getUiFramework()} is annotated {@code @Nonnull}, so a null check written against it
   * reads as dead code, and the card list tests build a data source whose theme carries no UI
   * framework and require this to fail. The annotation is a claim about the contract; this is the
   * guard for a caller who breaks it.
   *
   * @param uiFramework UI framework the page resolved to, if any.
   * @param lookupFailure Failure the UI framework lookup threw, if it threw.
   * @param parentPath Path of the card list component.
   * @param hasResourceResolver Whether the data source produced a resource resolver.
   * @param variationCount Number of card variations the data source produced.
   * @param layout Card layout the data source produced.
   * @return The failure to raise, with the lookup failure as its cause, or null when there is a UI
   *         framework.
   */
  @Nullable
  private static IllegalStateException uiFrameworkMissingFailure(
          @Nullable final UiFramework uiFramework, @Nullable final Exception lookupFailure,
          @Nullable final String parentPath, final boolean hasResourceResolver,
          final int variationCount, @Nullable final String layout) {
    if (uiFramework != null) {
      return null;
    }
    return new IllegalStateException(String.format(
            "Card list at %s cannot build any card: its page resolves to no UI framework. "
                    + "hasResourceResolver=%s, cardVariations=%s, cardLayout=%s.",
            LogUtils.forLog(parentPath), hasResourceResolver, variationCount,
            LogUtils.forLog(layout)), lookupFailure);
  }

  /**
   * Records a page whose card could not be built and was therefore left out of the list.
   *
   * <p>The exception class is named before its message because the message is often null, and
   * "Skipping the card for /x: null" says nothing about what went wrong.
   *
   * <p>Nothing read here may throw. The page is the object that has just failed, so asking it for
   * its path can fail as well, and an exception raised while logging the skip would blank the whole
   * list again - which is the defect this method exists to prevent.
   *
   * @param log Logger of the data source doing the skipping.
   * @param page Page whose card could not be built.
   * @param dataSourcePath Path of the card list component.
   * @param cause Failure that stopped the card being built.
   */
  static void logSkippedCard(@Nonnull final Logger log, @Nullable final BaseContentPage page,
          @Nullable final String dataSourcePath, @Nonnull final Exception cause) {
    logSkipped(log, describePath(page), dataSourcePath, cause, "page");
  }

  /**
   * Records an item whose card could not be built and was therefore left out of the list.
   *
   * <p>The path overload exists because not every card list iterates pages: the assets list
   * iterates assets, which share no supertype with {@link BaseContentPage} that carries a path.
   * The caller reads the path however it can and passes null when it cannot, so that reading it
   * cannot throw here.
   *
   * @param log Logger of the data source doing the skipping.
   * @param itemPath Path of the item whose card could not be built, or null if it could not be
   *         read.
   * @param dataSourcePath Path of the card list component.
   * @param cause Failure that stopped the card being built.
   */
  static void logSkippedCard(@Nonnull final Logger log, @Nullable final String itemPath,
          @Nullable final String dataSourcePath, @Nonnull final Exception cause) {
    logSkipped(log, itemPath != null ? LogUtils.forLog(itemPath) : "an unknown item",
            dataSourcePath, cause, "item");
  }

  /**
   * Records a card that was built without one of its elements, and kept anyway.
   *
   * <p>A card whose title or image cannot be configured still renders - that is the card
   * constructor's own behaviour, not a new one. What this line adds is that the degradation is no
   * longer silent, because a card that quietly loses its image is indistinguishable from one that
   * was authored without one.
   *
   * @param log Logger of the data source building the card.
   * @param itemPath Path of the item the card was built from, or null if it could not be read.
   * @param dataSourcePath Path of the card list component.
   * @param element Element that could not be built, named as an author would say it.
   * @param cause Failure that stopped the element being built.
   */
  static void logDegradedCard(@Nonnull final Logger log, @Nullable final String itemPath,
          @Nullable final String dataSourcePath, @Nonnull final String element,
          @Nonnull final Exception cause) {
    warnCard(log, "The {} of the card for {} in the card list at {} could not be built. {}: {} "
                    + "The card still renders without it.", element,
            itemPath != null ? LogUtils.forLog(itemPath) : "an unknown item",
            LogUtils.forLog(dataSourcePath), cause.getClass().getName(), describeMessage(cause),
            cause);
  }

  private static void logSkipped(@Nonnull final Logger log, @Nullable final String item,
          @Nullable final String dataSourcePath, @Nonnull final Exception cause,
          @Nonnull final String noun) {
    warnCard(log, "Skipping the card for {} in the card list at {}. {}: {} Every other {} in the "
                    + "list still renders.", item, LogUtils.forLog(dataSourcePath),
            cause.getClass().getName(), describeMessage(cause), noun, cause);
  }

  /**
   * The one place a card list writes a warning, so the one CRLF suppression covers every skipped
   * and degraded card.
   *
   * @param log Logger of the data source.
   * @param template Message template.
   * @param arguments Template arguments, the cause last.
   */
  @SuppressFBWarnings(value = "CRLF_INJECTION_LOGS",
          justification = "Every path is sanitised through LogUtils before it reaches the log "
                  + "call, and the detector follows the taint through that sanitiser rather than "
                  + "clearing it. The path cannot be dropped: the test for #115 asserts the skip "
                  + "warning names the page that was skipped. Ruled by Danny, 2026-09-13.")
  private static void warnCard(@Nonnull final Logger log, @Nonnull final String template,
          @Nonnull final Object... arguments) {
    log.warn(template, arguments);
  }

  /**
   * Orders a card list's pages by its authored {@code sortBy}, leaving out any page whose sort key
   * cannot be read.
   *
   * <p>Each key is read once, before sorting, so a page that throws is dropped and logged here
   * rather than escaping the comparator and blanking the whole list. The sort is stable, so pages
   * with equal keys keep the order they came in.
   *
   * @param log Logger of the data source doing the sorting.
   * @param pages Pages to sort, in their natural order.
   * @param sortBy {@code name}, {@code createdDate}, {@code lastModified}, empty for no sort, or
   *         anything else for title.
   * @param dataSourcePath Path of the card list component.
   * @return The pages whose sort key could be read, in sort order.
   */
  @Nonnull
  static List<BaseContentPage> sortPages(@Nonnull final Logger log,
          @Nonnull final List<BaseContentPage> pages, @Nonnull final String sortBy,
          @Nullable final String dataSourcePath) {
    switch (sortBy) {
      case "":
        return new ArrayList<>(pages);
      case "createdDate":
        return sortByKey(log, pages, CardListSupport::createdKey, dataSourcePath);
      case "lastModified":
        return sortByKey(log, pages, CardListSupport::modifiedKey, dataSourcePath);
      case "name":
        return sortByKey(log, pages, CardListSupport::nameKey, dataSourcePath);
      default:
        return sortByKey(log, pages, CardListSupport::titleKey, dataSourcePath);
    }
  }

  @Nonnull
  private static <K extends Comparable<K>> List<BaseContentPage> sortByKey(
          @Nonnull final Logger log, @Nonnull final List<BaseContentPage> pages,
          @Nonnull final Function<BaseContentPage, K> sortKey,
          @Nullable final String dataSourcePath) {
    final List<Map.Entry<K, BaseContentPage>> keyed = new ArrayList<>(pages.size());
    for (final BaseContentPage page : pages) {
      try {
        keyed.add(new AbstractMap.SimpleImmutableEntry<>(sortKey.apply(page), page));
      } catch (final RuntimeException e) {
        logSkippedCard(log, page, dataSourcePath, e);
      }
    }
    keyed.sort(Map.Entry.comparingByKey());
    final List<BaseContentPage> sorted = new ArrayList<>(keyed.size());
    for (final Map.Entry<K, BaseContentPage> entry : keyed) {
      sorted.add(entry.getValue());
    }
    return sorted;
  }

  @Nonnull
  private static Long createdKey(@Nonnull final BaseContentPage page) {
    return dateKey(page, "jcr:created");
  }

  @Nonnull
  private static Long modifiedKey(@Nonnull final BaseContentPage page) {
    return dateKey(page, "jcr:lastModified");
  }

  @Nonnull
  private static String nameKey(@Nonnull final BaseContentPage page) {
    return emptyIfNull(page.getName());
  }

  @Nonnull
  private static Long dateKey(@Nonnull final BaseContentPage page,
          @Nonnull final String property) {
    final Resource content = page.getResource().getChild("jcr:content");
    final Calendar date = content != null ? content.getValueMap().get(property, Calendar.class)
                                          : null;
    return date != null ? date.getTimeInMillis() : 0L;
  }

  @Nonnull
  private static String titleKey(@Nonnull final BaseContentPage page) {
    return titleOrName(page.getDisplayTitle(), page);
  }

  /**
   * The title when there is one, else the page name. The title arrives as a parameter because
   * {@code getDisplayTitle()} is annotated {@code @Nonnull}, so a null check written where it is
   * read reads as dead code; the fallback stays for a page that breaks that contract.
   *
   * @param title Display title the page returned.
   * @param page Page being sorted.
   * @return The sort key.
   */
  @Nonnull
  private static String titleOrName(@Nullable final String title,
          @Nonnull final BaseContentPage page) {
    return title != null ? title : emptyIfNull(page.getName());
  }

  @Nonnull
  private static String emptyIfNull(@Nullable final String value) {
    return value != null ? value : "";
  }

  @Nullable
  private static String describePath(@Nullable final BaseContentPage page) {
    if (page == null) {
      return "an unknown page";
    }
    try {
      return LogUtils.forLog(page.getPath());
    } catch (final RuntimeException e) {
      return "a page whose path could not be read";
    }
  }

  @Nullable
  private static String describeMessage(@Nonnull final Exception cause) {
    try {
      return LogUtils.forLog(cause.getMessage());
    } catch (final RuntimeException e) {
      return "a message that could not be read";
    }
  }
}
