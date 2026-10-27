# HDRG Vector Studio — 0.1 early preview

Independent subproject within ResolumeTools (not a nested Git repository or submodule). Original HDRG interface using familiar desktop design-editor layout patterns.

## Run
Open `index.html` directly in a modern desktop browser. No build step, external dependencies, network requests, or server required. From the repository portal, choose Vector Studio. Source works offline after downloading all three application files. No Windows installer exists yet.

## Implemented
- Dark workspace, left toolbar, contextual tool label, properties and layers.
- Rectangle / ellipse by dragging; click to place editable text.
- Move and select objects, change fill, name and font size; duplicate/delete.
- Bring to front / send to back; document size 32–8192 px; zoom.
- Undo/redo, save/open versioned `.hdrgvector` JSON with input validation.
- SVG and transparent PNG export. White canvas is a workspace background, not exported artwork.
- V/R/E/T shortcuts, Delete, Ctrl/Cmd+S, Ctrl/Cmd+Z, Ctrl/Cmd+Shift+Z.

Save a project before closing. No automatic recovery. On narrow phone displays the property panel is hidden; use a desktop for full editing.

## CDR requirement — release gate
Opening current-version CDR files as editable artwork is a REQUIRED product milestone, **not an available feature**. This preview deliberately explains that limitation when CDR is selected. No fabricated import success, renamed SVG, raster-only preview, or flattening may count as passing this requirement.

Decision still needed: must this work without an installed CorelDRAW? Candidate approaches:
1. Windows automation bridge to a compatible, licensed installation of CorelDRAW. Its export/translation fidelity must be verified; SDK is not a redistributable standalone Corel engine.
2. Independent CDR reader. Version and feature coverage require research and a maintained regression corpus.

Before claiming support: test user-provided current-version CDR documents with multi-page content, layers, curves, fonts/missing fonts, power clips, transparency, blends, gradients, embedded images and color profiles. Record exact authoring version/build, import backend, visual differences, editable-object differences and unsupported features. Keep original files untouched. Never silently flatten unsupported objects.

## Next milestones
1. Decide CDR backend and run compatibility proof of concept before marketing a full replacement.
2. Pen/Bézier, node editing, resize handles, multi-selection, groups, snapping, guides, alignment and boolean shapes.
3. Multi-page, bitmap and safe SVG import, font outlining, print-color/PDF pipeline.
4. Package desktop app, validate offline operation and build/test Windows installer.

This release has no CDR/PSD/AI import, CDR save, CMYK pipeline, native Photoshop/Corel effects, or desktop packaging.
