package com.fuchen.copybookgenerator.service.layout;

import com.fuchen.copybookgenerator.model.CopybookStyle;
import com.fuchen.copybookgenerator.model.FontSizeLevel;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class FontSizePresetRepository {

    private final JdbcTemplate jdbcTemplate;

    public FontSizePresetRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void ensureFontScheme(String schemeKey, String displayName) {
        jdbcTemplate.update("""
                MERGE INTO font_schemes (scheme_key, display_name, updated_at)
                KEY (scheme_key)
                VALUES (?, ?, CURRENT_TIMESTAMP)
                """, schemeKey, displayName);
    }

    public Optional<Long> findFontSchemeId(String schemeKey) {
        List<Long> ids = jdbcTemplate.query(
                "SELECT id FROM font_schemes WHERE scheme_key = ?",
                (rs, rowNum) -> rs.getLong("id"),
                schemeKey
        );
        return ids.stream().findFirst();
    }

    public void insertPreset(long fontSchemeId, FontSizePresetDefinition definition) {
        jdbcTemplate.update("""
                INSERT INTO font_size_presets (
                    font_scheme_id,
                    copybook_style,
                    font_size_level,
                    cell_size,
                    padding_ratio,
                    glyph_height,
                    target_glyph_height,
                    line_spacing,
                    glyph_spacing,
                    latin_inner_spacing_adjust,
                    vertical_align_offset_ratio,
                    updated_at
                )
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, CURRENT_TIMESTAMP)
                """,
                fontSchemeId,
                definition.style().name(),
                definition.fontSizeLevel().name(),
                definition.cellSize(),
                definition.paddingRatio(),
                definition.glyphHeight(),
                definition.targetGlyphHeight(),
                definition.lineSpacing(),
                definition.glyphSpacing(),
                definition.latinInnerSpacingAdjust(),
                definition.verticalAlignOffsetRatio()
        );
    }

    public boolean exists(long fontSchemeId, CopybookStyle style, FontSizeLevel fontSizeLevel) {
        Integer count = jdbcTemplate.queryForObject("""
                SELECT COUNT(1)
                FROM font_size_presets
                WHERE font_scheme_id = ?
                  AND copybook_style = ?
                  AND font_size_level = ?
                """, Integer.class, fontSchemeId, style.name(), fontSizeLevel.name());
        return count != null && count > 0;
    }

    public List<FontSizePresetDefinition> findByFontSchemeKey(String fontSchemeKey) {
        return jdbcTemplate.query("""
                SELECT p.copybook_style,
                       p.font_size_level,
                       p.cell_size,
                       p.padding_ratio,
                       p.glyph_height,
                       p.target_glyph_height,
                       p.line_spacing,
                       p.glyph_spacing,
                       p.latin_inner_spacing_adjust,
                       p.vertical_align_offset_ratio
                FROM font_size_presets p
                JOIN font_schemes s ON s.id = p.font_scheme_id
                WHERE s.scheme_key = ?
                ORDER BY p.font_size_level, p.copybook_style
                """, this::mapDefinition, fontSchemeKey);
    }

    public void upsertPreset(long fontSchemeId, FontSizePresetDefinition definition) {
        jdbcTemplate.update("""
                MERGE INTO font_size_presets (
                    font_scheme_id,
                    copybook_style,
                    font_size_level,
                    cell_size,
                    padding_ratio,
                    glyph_height,
                    target_glyph_height,
                    line_spacing,
                    glyph_spacing,
                    latin_inner_spacing_adjust,
                    vertical_align_offset_ratio,
                    updated_at
                )
                KEY (font_scheme_id, copybook_style, font_size_level)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, CURRENT_TIMESTAMP)
                """,
                fontSchemeId,
                definition.style().name(),
                definition.fontSizeLevel().name(),
                definition.cellSize(),
                definition.paddingRatio(),
                definition.glyphHeight(),
                definition.targetGlyphHeight(),
                definition.lineSpacing(),
                definition.glyphSpacing(),
                definition.latinInnerSpacingAdjust(),
                definition.verticalAlignOffsetRatio()
        );
    }

    private FontSizePresetDefinition mapDefinition(ResultSet resultSet, int rowNum) throws SQLException {
        return new FontSizePresetDefinition(
                CopybookStyle.valueOf(resultSet.getString("copybook_style")),
                FontSizeLevel.valueOf(resultSet.getString("font_size_level")),
                getNullableInteger(resultSet, "cell_size"),
                getNullableDouble(resultSet, "padding_ratio"),
                getNullableInteger(resultSet, "glyph_height"),
                getNullableInteger(resultSet, "target_glyph_height"),
                getNullableInteger(resultSet, "line_spacing"),
                getNullableInteger(resultSet, "glyph_spacing"),
                getNullableInteger(resultSet, "latin_inner_spacing_adjust"),
                getNullableDouble(resultSet, "vertical_align_offset_ratio")
        );
    }

    private Integer getNullableInteger(ResultSet resultSet, String columnName) throws SQLException {
        int value = resultSet.getInt(columnName);
        return resultSet.wasNull() ? null : value;
    }

    private Double getNullableDouble(ResultSet resultSet, String columnName) throws SQLException {
        double value = resultSet.getDouble(columnName);
        return resultSet.wasNull() ? null : value;
    }
}
