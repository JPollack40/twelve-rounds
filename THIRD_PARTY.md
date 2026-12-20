# Third-party material

Twelve Rounds' own code and art are under the [MIT License](LICENSE). The files below are not. They
belong to someone else, or came from an outside tool whose terms decide who owns them. Each keeps its
own license or terms, and none of it is covered by this repo's MIT License.

| What | Where | Owner | License or terms | Can a public repo share it? |
|---|---|---|---|---|
| Three.js r160 | `src/vendor/three.min.js`; inlined in `docs/` and `Twelve-Rounds-offline.html`; loaded from cdnjs by the claude.ai build | Three.js authors | MIT | Yes, with its notice kept |
| Google Fonts: Alfa Slab One, Barlow, Barlow Condensed | Loaded from fonts.googleapis.com at run time; no font files are in the repo | Their designers | SIL Open Font License 1.1 | Not shipped here, so nothing to share |
| Gradle wrapper | `android/gradlew`, `android/gradlew.bat`, `android/gradle/wrapper/` | Gradle authors | Apache License 2.0 | Yes |
| Mixamo animations (32 clips) | `tools/mixamo/*.fbx`, except the two T-poses | Adobe | Adobe's Mixamo terms | **Open question (below)** |
| Mixamo auto-rig of the boxer models | `tools/mixamo/T-Pose Male.fbx`, `T-Pose Female.fbx` | Adobe's rig on the models below | Adobe's Mixamo terms, plus the models' own terms | **Open question (below)** |
| Motion data baked from those clips | `assets/mocap.json`; embedded in every build | Derived from Adobe's clips | Adobe's Mixamo terms | Yes inside the game; as loose data, see below |
| Generated base models | `assets/models/boxer_base_m.glb`, `boxer_base_m_src.glb`, `boxer_base_f_src.glb` | Depends on the tool that made them | That tool's terms | **Open question (below)** |
| Models made from them | `assets/models/boxer.glb`, `boxer_f.glb`; `tools/mixamo/boxer_m.zip`, `boxer_f.zip`; embedded in every build | Same as the base models | Same as the base models | **Open question (below)** |
| Duncan V. model | `assets/models/duncan_src.glb`, `duncan.glb`; `tools/mixamo/DUNCAN_HUMANOID_v5.zip`; embedded in every build | Not recorded in the repo | Not recorded | **Open question (below)** |

## Three.js

Copyright 2010-2023 Three.js Authors. MIT License. The copyright and license line at the top of
`three.min.js` must stay in place, and it does in the built files. Full text:

> The MIT License
>
> Copyright © 2010-2023 three.js authors
>
> Permission is hereby granted, free of charge, to any person obtaining a copy of this software and
> associated documentation files (the "Software"), to deal in the Software without restriction,
> including without limitation the rights to use, copy, modify, merge, publish, distribute,
> sublicense, and/or sell copies of the Software, and to permit persons to whom the Software is
> furnished to do so, subject to the following conditions:
>
> The above copyright notice and this permission notice shall be included in all copies or
> substantial portions of the Software.
>
> THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR IMPLIED, INCLUDING BUT
> NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND
> NONINFRINGEMENT. IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES
> OR OTHER LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, OUT OF OR IN
> CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.

## Google Fonts

Alfa Slab One (by JM Solé), Barlow and Barlow Condensed (by Jeremy Tribby) are under the
[SIL Open Font License 1.1](https://openfontlicense.org). The game asks Google Fonts for them when it
starts. No font files are in this repo or in the Android app. If the fonts can't load, the game falls
back to the device's own fonts.

## Gradle wrapper

The standard Gradle wrapper scripts and `gradle-wrapper.jar`, under the
[Apache License 2.0](https://www.apache.org/licenses/LICENSE-2.0). Their headers say so.

## Open questions

These need an answer from the repo owner before the repo is called fully in order. Nothing has been
removed or moved while they're open.

### Mixamo files

What they are:

- The 32 clips in `tools/mixamo/` are raw Mixamo animation FBX files. They hold only Mixamo's skeleton
  and motion, with no Adobe characters in them.
- The two T-pose files are the boxer models after Mixamo's auto-rigger: the boxer mesh on Mixamo's
  skeleton.
- `assets/mocap.json` is the game's own compact bake of the clips (`tools/bake_mocap.js`). It's
  embedded in every build.

The concern: Adobe lets you use Mixamo animations royalty-free inside your own projects, games included.
As far as we know, its terms don't let you share the raw files on their own, and a public repo does
exactly that. **This hasn't been checked against Adobe's current wording yet**: Adobe's help site
couldn't be reached when this file was written. Read the
[Mixamo FAQ](https://helpx.adobe.com/creative-cloud/faq/mixamo-faq.html) before deciding.

If the raw files can't be shared, the likely fix is to take `tools/mixamo/*.fbx` out of the public repo
and keep them privately. They're only needed to re-bake `mocap.json`. Shipping the baked motion inside
the game should be fine, since that's use in a project.

### The generated boxer models

The men's and women's base models were made with an outside 3D generator. The repo doesn't record which
one, or which plan was used. Who owns the output, and whether it may be shared, depends on that tool's
terms. Some free plans grant the tool a license, ask for credit, or keep ownership. Note the tool and the
terms that applied, then say here whether the models may be shared.

### Duncan V.

The Duncan model was supplied for the game, and the repo doesn't record where it came from. In the game
he's "everyone's favorite office mascot". If he's based on a real company's mascot or another
character, that owner's rights apply to the model and his likeness, whoever built the mesh. Note where
he came from here.
