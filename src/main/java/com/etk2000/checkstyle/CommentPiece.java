package com.etk2000.checkstyle;

import javax.annotation.Nonnull;

/**
 * The part of one comment written on one line of a span, as {@link SpanComments} scans it.
 *
 * @param line           the line it is on
 * @param index          where it starts on that line
 * @param text           exactly as written
 * @param continuesBlock whether it carries on a block comment opened on an earlier line
 * @param runsOn         whether it is a block comment still open at the end of the line
 */
record CommentPiece(int line, int index, @Nonnull String text, boolean continuesBlock, boolean runsOn) {}