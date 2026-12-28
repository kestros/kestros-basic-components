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

package io.kestros.cms.components.basic.api.content;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * Heading levels a heading element can render at.
 */
@SuppressFBWarnings(value = "METHOD_NULLABILITY",
    justification = "javac 15+ generates a synthetic $values() method on every enum, which source "
        + "cannot annotate, and the Kestros nullability detector exempts values/valueOf but not "
        + "$values. Remove once #1359 fixes the detector. Ruled by Danny, 2026-09-29.")
public enum HeadingLevels {
  H1("Heading 1", "h1"),
  H2("Heading 2", "h2"),
  H3("Heading 3", "h3"),
  H4("Heading 4", "h4"),
  H5("Heading 5", "h5"),
  H6("Heading 6", "h6");

  private String displayText;
  private String value;

  HeadingLevels(String displayText, String value) {
    this.displayText = displayText;
    this.value = value;
  }

  /**
   * Heading level matching the given stored value.
   *
   * @param value Stored value to look up.
   * @return Heading level matching the given value, or null if none matches.
   */
  @Nullable
  public static HeadingLevels lookup(@Nonnull String value) {
    for (HeadingLevels level : HeadingLevels.values()) {
      if (level.getValue().equals(value)) {
        return level;
      }
    }
    return null;
  }

  /**
   * Text shown to an author when choosing this heading level.
   *
   * @return Text shown to an author when choosing this heading level.
   */
  @Nonnull
  public String getDisplayText() {
    return displayText;
  }

  /**
   * Value this heading level is stored as.
   *
   * @return Value this heading level is stored as.
   */
  @Nonnull
  public String getValue() {
    return value;
  }

}
