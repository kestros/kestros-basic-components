package io.kestros.cms.components.basic.api.structure;

import javax.annotation.Nullable;

/**
 * Section container element. Generally these are styled groupings of elements, often with
 * background images or colors.
 */
public interface KestrosSection extends KestrosContainer {

  /**
   * Background image for the section.
   *
   * @return Background image for the section.
   */
  @Nullable
  String getBackgroundImage();

  /**
   * Whether the background image scrolls with a parallax effect.
   *
   * @return Whether the background image scrolls with a parallax effect.
   */
  default boolean isParallax() {
    return false;
  }

  /**
   * Parallax scroll speed for the background image.
   *
   * @return Parallax scroll speed, or null when none is set.
   */
  @Nullable
  default String getParallaxSpeed() {
    return null;
  }
}