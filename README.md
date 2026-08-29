# 3D renderer

CPU based 3D renderer for `.obj` files in Scala 3, rendered in a ScalaFX window.

![renderer](screenshots/renderer.png)

## What it does

You can orbit around a model, pan, zoom, and flip a few settings like wireframe, backface culling, and flat lighting. There's a file dialog plus drag-and-drop to load models, and it prints the FPS and face/vertex counts in the corner. The parser fan-triangulates n-gons so quads work fine.

## Whats different

Rather than `Vector3` objects, all the vertex and face data lives in flat `IArray` buffers. `Vertex` and `Face` are opaque types. As far as the runtime knows they're just `Int`s pointing into the buffer, but the compiler won't let you mix them up with a regular `Int`. Accessing `vertex.x` is an `inline` extension method, so once the compiler inlines it there's no wrapper object left, meaning it's a zero-cost-abstraction.

A `Layout` stores where each attribute lives in the buffer, and offsets get computed once up front, so finding a face's vertices is `faceIndex * stride + offset`.

For the actual rendering, vertex transforms and face processing run over Scala parallel collections. Hidden faces get skipped and the visible ones grab their slot with an atomic counter, then everything's sorted back to front and drawn (using painter's algorithm, since there's no z-buffer).

## Known issues

- Depth sorting is per-face, so triangles that overlap or sit too close together flicker
- The OBJ parser only really reads `v` and `f` lines and silently skips everything else, so a malformed file just renders wrong instead of erroring
- Models end up looking a bit opaque, which is a ScalaFX quirk with solid polygon fills

## Running

```sh
sbt run
```

It opens with a cube. Load your own model through the button or by dropping a file on the window.

## Controls

| Input | Action |
| --- | --- |
| Left-drag | Orbit |
| Shift + left-drag | Pan |
| Scroll wheel | Zoom |

Some test models are in `obj/`.

![stress test](screenshots/stress_test.png)
