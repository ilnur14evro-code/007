Android port 007: GPL-3.0-only. Android frontend is new; upstream is fetched unmodified from https://github.com/KranX/Vangers at upstream.lock. No game assets bundled.

Upstream notices:

# Licensing

Different parts of this repository are distributed under different licenses.

## Source code

The Vangers source code is distributed under the GNU General Public License
version 3. See [`LICENSE`](LICENSE).

## Fostral world data

Except where otherwise noted, every file under
[`data/thechain/fostral/`](data/thechain/fostral/) is distributed under the
Creative Commons Attribution-ShareAlike 4.0 International license
(`CC-BY-SA-4.0`). See
[`LICENSES/CC-BY-SA-4.0.txt`](LICENSES/CC-BY-SA-4.0.txt) for the complete legal
text.

Copyright © Association K-D Lab

The requested attribution is:

> "Vangers — Fostral world data" by Association K-D Lab

When redistributing modified data, indicate that changes were made as required
by the license. The canonical source is:

https://github.com/KranX/Vangers/tree/master/data/thechain/fostral

The generated `output.vmt` terrain-change cache is not part of the published
data set and is intentionally excluded from the repository.

## Other game resources

No license for other Vangers game resources is granted by the inclusion of the
Fostral data. Unless a resource carries its own explicit license notice, it is
not covered by `CC-BY-SA-4.0`.

The licenses in this repository do not grant rights to Vangers names, logos,
or other trademarks.

app/vendor/src/settings/text_encoding.{cpp,h}: unmodified upstream Vangers source, GPLv3, revision in upstream.lock. Android JNI integration added 2026-12-23.

libClunk, Netive Media Group, LGPL 2.1 or later. Sources: https://github.com/stalkerg/clunk/tree/b52d1fda2237ef9ec81d09664ad2bb3aadd0de68. Static build via app/CMakeLists.txt. KEMAR data: Bill Gardner and Keith Martin, Copyright 1994 MIT Media Laboratory.

FFmpeg 7.1.3, LGPL 2.1 or later, unmodified: https://github.com/FFmpeg/FFmpeg/tree/f46e514491172d15bd74b4abb1814cd2f05a763e. Build options: tools/ffmpeg-android.sh.
