# Scientific & Data Sources

## JPL / NAIF

- JPL Planetary and Lunar Ephemerides:
  https://ssd.jpl.nasa.gov/planets/eph_export.html
- NAIF generic planetary SPK kernels:
  https://naif.jpl.nasa.gov/pub/naif/generic_kernels/spk/planets/
- NAIF planetary kernel summaries:
  https://naif.jpl.nasa.gov/pub/naif/generic_kernels/spk/planets/aa_summaries.txt
- NAIF checksums:
  https://naif.jpl.nasa.gov/pub/naif/generic_kernels/spk/planets/aa_checksums.txt
- SPK Required Reading:
  https://naif.jpl.nasa.gov/pub/naif/toolkit_docs/C/req/spk.html
- DAF Required Reading:
  https://naif.jpl.nasa.gov/pub/naif/toolkit_docs/C/req/daf.html

## Prayer-time model notes

- FAST solar geometry follows standard Meeus/NOAA-style analytical solar-position equations.
- Sunrise/sunset use the conventional solar-center altitude target near −0.833° plus horizon dip for observer elevation.
- Fajr/Isha angles are method-dependent and selectable in the UI.
- High-latitude handling is explicitly selectable and is not silently imposed.

## Geographic data

The project includes an offline world/city dataset prepared in earlier project stages from open geographic sources. The UI keeps Palestine as فلسطين and Jerusalem as القدس in accordance with the project naming policy.

## DE440 Web Pack in v0.8.0

For browser-first automatic precision, v0.8.0 can fetch the limited `de440s_1990_2040.bsp` excerpt hosted by the public QGIS Earth/Sun/Moon plugin repository:

- https://github.com/hamiltoncj/qgis-earthsunmoon-plugin
- https://raw.githubusercontent.com/hamiltoncj/qgis-earthsunmoon-plugin/main/data/de440s_1990_2040.bsp

The original planetary ephemeris family is JPL DE440s. The application reads coverage and required segments from the SPK itself rather than trusting the filename.
