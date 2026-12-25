# Third-Party Notices

## Vendored dependencies in 1.0

The Weave 1.0 core ships exactly one third-party dependency, vendored under
`libs/`. No other library, test framework, or runtime dependency is fetched or
referenced by the committed sources.

### ASM 9.7

| | |
| --- | --- |
 | Artifact | `org.objectweb.asm:asm:9.7` |
 | Local copy | `libs/asm-9.7.jar` |
 | SHA-1 | `073d7b3086e14beb604ced229c302feff6449723` |
 | License | BSD 3-Clause ("BSD-3-Clause") |
 | Project home | http://asm.ow2.org |
 | License text | https://asm.ow2.io/LICENSE.txt |
 | Maven Central | https://repo1.maven.org/maven2/org/objectweb/asm/asm/9.7/ |

ASM is "a very small and fast Java bytecode manipulation framework"
(implementation title from the jar manifest). It is used only for class
reading, class generation, and method-visitor based transformation in the
core pipeline.

### BSD 3-Clause License (summary)

Redistribution and use in source and binary forms, with or without
modification, are permitted under the BSD 3-Clause conditions: the original
copyright notice, the conditions list, and the disclaimer are retained;
neither the name of the copyright holder nor contributors may be used to
endorse or promote derived products without prior written permission; the
software is provided "as is" without warranty. The full governing text is the
ASL/BSD license published at the URL above; this summary is not the license.

## First-party license

The Weave framework itself is licensed under the Weave custom license; see [`LICENSE`](../LICENSE).
