# SMSNode third-party licenses

The following components have their own licenses. The components included depend on the platform and build.

## Desktop Java runtime

Desktop installers include a Java runtime built with jlink and jpackage. Official CI builds use Eclipse Temurin 17 on Windows and Linux and Temurin 21 on macOS. Copyright Oracle and/or its affiliates and the Eclipse Adoptium contributors. The runtime has its own [GPL version 2](licenses/GPL-2.0.txt) and [Classpath Exception](licenses/Classpath-exception-2.0.txt). See the legal directory of the installed runtime for the licenses of individual components.

For releases with source bundles, download the matching jvm-sources archive from [GitHub Releases](https://github.com/vasmarfas/SMSNode/releases). It includes the JDK version, source archive, checksum and packaging configuration.

### Written offer for the Java runtimes

For at least three years after each distribution of a SMSNode binary that includes one of these Java runtimes, vasmarfas offers any third party a complete machine-readable copy of the corresponding source code for the exact runtime distributed, including any modifications and the scripts used to control compilation and installation. This offer is made under section 3(b) of GPL version 2. The source will be supplied under sections 1 and 2 of that license on a medium customarily used for software interchange, for no more than the cost of physically distributing it. Email [admin@vasmarfas.com](mailto:admin@vasmarfas.com) with the SMSNode version, platform and package name to identify the build.

## Apache License 2.0

See [Apache-2.0.txt](Apache-2.0.txt) for the full text.

- Kotlin, kotlinx.coroutines, kotlinx.serialization, kotlinx.datetime, kotlinx.io and JetBrains annotations.
- Compose Multiplatform, Material 3, Material Icons, Skiko and the JetBrains Runtime API.
- AndroidX, including Activity, Compose, Fragment, Lifecycle and Navigation, and the JetBrains multiplatform ports.
- Ktor, OkHttp and Okio.
- Firebase Crashlytics, Firebase Installations and the Apache-licensed Firebase Android SDK modules.
- Android Data Transport, Guava, Error Prone annotations, J2ObjC annotations, JSR-305, javax.inject and JSpecify.

## Google services on Android

Firebase Analytics, the measurement connector and Google Play services modules are subject to the [Android SDK License Agreement](https://developer.android.com/studio/terms.html). The [Firebase terms](https://firebase.google.com/terms) apply to the services.

## SLF4J API 2.0.17 (MIT)

Copyright (c) 2004-2022 QOS.ch Sarl (Switzerland)
All rights reserved.

Permission is hereby granted, free  of charge, to any person obtaining
a  copy  of this  software  and  associated  documentation files  (the
"Software"), to  deal in  the Software without  restriction, including
without limitation  the rights to  use, copy, modify,  merge, publish,
distribute,  sublicense, and/or sell  copies of  the Software,  and to
permit persons to whom the Software  is furnished to do so, subject to
the following conditions:

The  above  copyright  notice  and  this permission  notice  shall  be
included in all copies or substantial portions of the Software.

THE  SOFTWARE IS  PROVIDED  "AS  IS", WITHOUT  WARRANTY  OF ANY  KIND,
EXPRESS OR  IMPLIED, INCLUDING  BUT NOT LIMITED  TO THE  WARRANTIES OF
MERCHANTABILITY,    FITNESS    FOR    A   PARTICULAR    PURPOSE    AND
NONINFRINGEMENT. IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE
LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY, WHETHER IN AN ACTION
OF CONTRACT, TORT OR OTHERWISE,  ARISING FROM, OUT OF OR IN CONNECTION
WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.

## Checker Framework qualifiers 3.12.0 (MIT)

Checker Framework qualifiers
Copyright 2004-present by the Checker Framework developers

MIT License:

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in
all copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN
THE SOFTWARE.

## Skia (BSD 3-Clause)

Copyright (c) 2011 Google Inc. All rights reserved.

Redistribution and use in source and binary forms, with or without
modification, are permitted provided that the following conditions are
met:

  * Redistributions of source code must retain the above copyright
    notice, this list of conditions and the following disclaimer.

  * Redistributions in binary form must reproduce the above copyright
    notice, this list of conditions and the following disclaimer in
    the documentation and/or other materials provided with the
    distribution.

  * Neither the name of the copyright holder nor the names of its
    contributors may be used to endorse or promote products derived
    from this software without specific prior written permission.

THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS
"AS IS" AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT
LIMITED TO, THE IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR
A PARTICULAR PURPOSE ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT
OWNER OR CONTRIBUTORS BE LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL,
SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT
LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES; LOSS OF USE,
DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND ON ANY
THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT
(INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE
OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
