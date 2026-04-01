package com.fuchen.copybookgenerator.service.layout;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.fuchen.copybookgenerator.model.CopybookStyle;
import com.fuchen.copybookgenerator.model.FontSizeLevel;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.sql.DataSource;
import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;

class DatabaseFontSizePresetLookupTest {

    @TempDir
    Path tempDir;

    private FontSizePresetRepository repository;
    private DatabaseFontSizePresetLookup lookup;

    @BeforeEach
    void setUp() throws Exception {
        JdbcDataSource dataSource = new JdbcDataSource();
        Path databasePath = tempDir.resolve("font-size-config").resolve("copybook");
        Files.createDirectories(databasePath.getParent());
        dataSource.setURL("jdbc:h2:file:" + databasePath.toAbsolutePath() + ";MODE=LEGACY;DB_CLOSE_ON_EXIT=FALSE");
        dataSource.setUser("sa");
        dataSource.setPassword("");

        ResourceDatabasePopulator populator = new ResourceDatabasePopulator(new ClassPathResource("db/font-size-schema.sql"));
        populator.execute(dataSource);

        repository = new FontSizePresetRepository(new JdbcTemplate(dataSource));
        new FontSizePresetBootstrap(repository).run(null);
        lookup = new DatabaseFontSizePresetLookup(repository);
    }

    @Test
    void shouldBootstrapDefaultSchemeAndSixDefaultPresets() {
        DataSource dataSource = ((JdbcTemplateAccessor) () -> repository).jdbcTemplate().getDataSource();
        assertNotNull(dataSource);
        JdbcTemplate jdbcTemplate = ((JdbcTemplateAccessor) () -> repository).jdbcTemplate();

        Integer schemes = jdbcTemplate.queryForObject("SELECT COUNT(1) FROM font_schemes", Integer.class);
        Integer presets = jdbcTemplate.queryForObject("SELECT COUNT(1) FROM font_size_presets", Integer.class);

        assertEquals(1, schemes);
        assertEquals(6, presets);
    }

    @Test
    void shouldResolveDefaultPresetsFromDatabase() {
        RequestFontSizeLayoutParams medium = lookup.resolve(DefaultFontSizePresetCatalog.DEFAULT_FONT_SCHEME_KEY, FontSizeLevel.MEDIUM);

        assertEquals(180, medium.standardPreset().cellSize());
        assertEquals(0.14d, medium.standardPreset().paddingRatio());
        assertEquals(190, medium.compactPreset().glyphHeight());
        assertEquals(150, medium.compactPreset().targetGlyphHeight());
        assertEquals(18, medium.compactPreset().lineSpacing());
        assertEquals(10, medium.compactPreset().glyphSpacing());
    }

    @Test
    void shouldFallBackToDefaultsWhenPresetRowsAreMissing() {
        long fontSchemeId = repository.findFontSchemeId(DefaultFontSizePresetCatalog.DEFAULT_FONT_SCHEME_KEY).orElseThrow();
        JdbcTemplate jdbcTemplate = ((JdbcTemplateAccessor) () -> repository).jdbcTemplate();
        jdbcTemplate.update("""
                DELETE FROM font_size_presets
                WHERE font_scheme_id = ?
                  AND copybook_style = ?
                  AND font_size_level = ?
                """, fontSchemeId, CopybookStyle.COMPACT.name(), FontSizeLevel.SMALL.name());

        RequestFontSizeLayoutParams small = lookup.resolve(DefaultFontSizePresetCatalog.DEFAULT_FONT_SCHEME_KEY, FontSizeLevel.SMALL);

        assertEquals(154, small.standardPreset().cellSize());
        assertEquals(165, small.compactPreset().glyphHeight());
        assertEquals(0.03d, small.compactPreset().verticalAlignOffsetRatio());
    }

    @FunctionalInterface
    private interface JdbcTemplateAccessor {
        FontSizePresetRepository repository();

        default JdbcTemplate jdbcTemplate() {
            try {
                var field = FontSizePresetRepository.class.getDeclaredField("jdbcTemplate");
                field.setAccessible(true);
                return (JdbcTemplate) field.get(repository());
            } catch (ReflectiveOperationException ex) {
                throw new IllegalStateException(ex);
            }
        }
    }
}
