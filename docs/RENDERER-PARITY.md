# Renderer Parity Checklist (master 1.20.1 -> 1.21.11)

Renderer stage is done only when every item below matches master screenshots.

## 1. Rounded rectangles
- [ ] solid fill: corner radii per-corner, 1px AA edge (SDF smoothstep -0.5..0.5)
- [ ] gradient fill (vertical, Color1 -> Color2)
- [ ] stroke (StrokeWidth, distance to edge)
- [ ] nested transforms (panel scale/translate animation) match master
- Params: HalfSize / Radii / Color1 / Color2 / UseGradient / StrokeWidth (master layout)

## 2. Fonts
- [ ] AWT GlyphPage rasterization (no stbtt) identical glyph shapes to master
- [ ] width metrics match master `CustomFont.width`
- [ ] baseline/ascent match master (no 1-2px drift at 12/14/16/18px)
- [ ] shadow (0.5,0.5 offset) and glow color/blur match

## 3. Blur / shadow
- [ ] GaussianBlur radius/iterations equal master
- [ ] ShadowFactory spread/alpha curve equal master
- Allowed change: FBO ping-pong -> 1.21.11 post-effect pipeline, must be visually equal

## 4. Clipping
- [ ] nested clip (StencilHelper) matches master, incl. rounded clip
- [ ] clip affects children and restores correctly

## 5. Integration
- [ ] ClickGUI all panels/rows/tooltips/popups use the new renderer
- [ ] HUD elements use the new renderer
- [ ] no GuiGraphics fill/fillGradient based rounded rects remain in ClickGUI/HUD

Each downgrade must be recorded in the commit message: old implementation, new implementation, visual equivalence (yes/no).