# DE440 Web Pack provenance

ALBAZ PRAYER ATLAS v0.8.0 uses an optional automatic browser-loaded DE440s excerpt for modern dates.

- Web Pack file: `de440s_1990_2040.bsp`
- Remote source:
  `https://raw.githubusercontent.com/hamiltoncj/qgis-earthsunmoon-plugin/main/data/de440s_1990_2040.bsp`
- Upstream project:
  `https://github.com/hamiltoncj/qgis-earthsunmoon-plugin`
- Original JPL/NAIF planetary ephemeris family:
  `https://naif.jpl.nasa.gov/pub/naif/generic_kernels/spk/planets/`

The application validates the DAF/SPK structure, verifies DE440 identity, and requires Sun (10), Earth-Moon barycenter (3), and Earth (399) segments before activation.

For full DE440/DE440s coverage, the user may select an official BSP file locally in Scientific View.
