# LDRAM

LDRAM is the **L**ego **DR**aw **A**ni**M**ation language and processing engine.  LDRAM builds on the LDRAW file format and adds additional instructions files in order to build a video.

## 1. Use LDRAW to create a Scene

There is no prescribed way to create a LDRAW file - you are free to use whatever programs or utilities that you are comfortable with.  LDRAM supports both single-component LDRAW files (.ldr) as well as multi-component project files (.mpd).

As a sample, the following file creates a wall of bricks on a baseplate, with two 2x2 bricks on the ground in front of the wall.  This file is, admittedly, a bit of an eye-glazer to look at in its text format, but it can be copied into any LDRAW viewing utility to see this scene.

The specifics of the LDRAW file format are (mostly) beyond the scope of this documentation.  A basic, un-nuanced description is this: each line in the file describes the position and orientation of an individual component (usually a piece, but it could also be a more complex submodel made up of multiple pieces, or it could be the individual lines and triangles that make up the pieces).  Also, and importantly for LDRAM, both comments and meta-commands in an LDRAW file is any line starting with `0`.  Different LDRAW tools can understand different metadata-commands, so any meta-command not understood is simply treated as a comment.

```
0 FILE twobricks.mpd
1 15 -150 40 0 1 0 0 0 1 0 0 0 1 3010.dat
1 15 -70 40 0 1 0 0 0 1 0 0 0 1 3010.dat
1 15 10 40 0 1 0 0 0 1 0 0 0 1 3010.dat
1 15 90 40 0 1 0 0 0 1 0 0 0 1 3010.dat
1 15 -170 16 0 1 0 0 0 1 0 0 0 1 3004.dat
1 15 -110 16 0 1 0 0 0 1 0 0 0 1 3010.dat
1 15 -30 16 0 1 0 0 0 1 0 0 0 1 3010.dat
1 15 50 16 0 1 0 0 0 1 0 0 0 1 3010.dat
1 15 110 16 0 1 0 0 0 1 0 0 0 1 3004.dat
1 15 -150 -8 0 1 0 0 0 1 0 0 0 1 3010.dat
1 15 -70 -8 0 1 0 0 0 1 0 0 0 1 3010.dat
1 15 10 -8 0 1 0 0 0 1 0 0 0 1 3010.dat
1 15 90 -8 0 1 0 0 0 1 0 0 0 1 3010.dat
1 15 -170 -32 0 1 0 0 0 1 0 0 0 1 3004.dat
1 15 -110 -32 0 1 0 0 0 1 0 0 0 1 3010.dat
1 15 -30 -32 0 1 0 0 0 1 0 0 0 1 3010.dat
1 15 50 -32 0 1 0 0 0 1 0 0 0 1 3010.dat
1 15 110 -32 0 1 0 0 0 1 0 0 0 1 3004.dat
1 15 -150 -56 0 1 0 0 0 1 0 0 0 1 3010.dat
1 15 -70 -56 0 1 0 0 0 1 0 0 0 1 3010.dat
1 15 10 -56 0 1 0 0 0 1 0 0 0 1 3010.dat
1 15 90 -56 0 1 0 0 0 1 0 0 0 1 3010.dat
1 7 -30 64 -30 1 0 0 0 1 0 0 0 1 3867.dat
1 4 -70 40 -50 1 0 0 0 1 0 0 0 1 3003.dat
1 4 10 40 -50 1 0 0 0 1 0 0 0 1 3003.dat
0 NOFILE
```
**File 1.1 - twobricks.mpd**

## 2. Annotate the Scene to define Actors

An _Actor_ is anything in a Scene file that can move.  Actors are created by annotating parts of the LDRAW Scene file to indicate what the actors are.

A LDRAM annotation is simply a meta-command in an LDRAW file that starts with the text `LDRAM`.  Additional parameters can then be specified for the annotation.  The most basic of these is the `NAME` parameter, which indicates the name of an actor - and is required to be the first parameter after the `LDRAM` text.  All actors in a scene must have a unique name, so that you can reference them in the LDRAM file.  (A bit more on that later, as the "name" they are referenced by can be a bit more complex than the simple one discussed here).  A full listing of parameters follows

| Name | Data Type | Comments |
|------|-----------|----------|
| NAME | string     | Defines the name of the Actor |
| ROTATION_POINT | `point` | Defines the point around which the Actor will rotate, in the context that the Actor is placed in.  In `X Y Z` format, where `X`, `Y`, and `Z` are decimals indicating those coordinates.  See note below; while this is currently able to be specified, it is not as of yet used. |
| ISA | string | Defines a list of classes that the Actor belongs to.  See section below on Classes in LDRAM for more information. |
| ALPHA | integer (0-255) | Defines how transparent the Actor is.  Note that transparency is currently only supported for actors in an image scene; actors in an LDRAW scene are either visible or not.  See the section below on the `HIDE` and `SHOW` statements. |
| RELATIVE_MATRIX | matrix | The actor's relative position in the scene.  Typically calculated and not specified by the user.  It is in the format `X Y Z a1 a2 a3 b1 b2 b3 c1 c2 c3`, where `X`, `Y`, and `Z` are decimals indicating the position of the actor and `a1` through `c3` are a matrix representaing the rotation and scaling in the 3D perspective |

In the following example, we have annotated the last two lines of the LDRAW file provided above, naming the two actors `brick1` and `brick2`.

```
.
.
.
0 LDRAM NAME brick1
1 4 -70 40 -50 1 0 0 0 1 0 0 0 1 3003.DAT
0 LDRAM NAME brick2
1 4 10 40 -50 1 0 0 0 1 0 0 0 1 3003.DAT
```
**File 2.1 - twobricks.mpd (edited snippet)**

In LDRAM, objects can be nested inside one another.  For example, the following file snippet describes an airplane.

```

0 FILE Airplane.ldr
0 Name: Airplane
0 LDRAM NAME plane
1 0 0 0 0 1 0 0 0 1 0 0 0 1 plane.ldr
0 NOFILE
0
0 FILE plane.ldr
0 airplane
0 Name: plane.ldr
0 LDRAM NAME prop1
1 0 -230 -58 114 0 0 -1 1 0 0 0 -1 0 2421.dat
0 LDRAM NAME prop2
1 0 -150 -58 114 0 0 -1 1 0 0 0 -1 0 2421.dat
0 LDRAM NAME prop3
1 0 50 -58 114 0 0 -1 1 0 0 0 -1 0 2421.dat
0 LDRAM NAME prop4
1 0 130 -58 114 0 0 -1 1 0 0 0 -1 0 2421.dat
.
.
.
```
**File 2.2 - plane.mpd (snippit)**

Note that the `plane` actor refers to the `plane.ldr` model, but that model contains child actors (the propellers:  `prop1`, `prop2`, etc.)

## 3. Write the Script

A _Script_ is the set of actions that a set of actors performs. These files are the backbone of LDRAM and typically have the `.ldram` extension.  How to wite a script file - and understanding the LDRAM language in general - is the primary concern of the rest of this document, but to start with, a simple example script file is presented below.

```
#SCENE "twobricks.mpd";

2 SHIFT (brick2, !{0, -40, 0}, 2);
4 SHIFT (brick2, !{-80, 0, 0}, 2);
6 SHIFT (brick2, !{0, 16, 0}, 2);
10 END;
```
**File 3.1 - Shift.ldram**

These two files - `twobricks.mpd` and `Shift.ldram` - are then used as resources by LDRAM to construct the movie file.  Running LDRAM (either via LDRAM Desktop or LDRAM Hub; documentation on how to do that is located in those projects) produces the following output:

![Shift - brick2 moves to the top of brick 1](./doc/shortshift.gif)
**Clip 3.2 - output of Shift.ldram**

Let's take a closer look at the script file to see what is going on.

```
#SCENE "twobricks.mpd";
```

This line instructs LDRAM to load the scene file "twobricks.mpd."  The Scene file is expected to be annotated with actors, as outlined above.

```
2 SHIFT (brick2, !{0, -40, 0}, 2);
4 SHIFT (brick2, !{-80, 0, 0}, 2);
6 SHIFT (brick2, !{0, 16, 0}, 2);
```
These lines define movement.  They are all similar, so let's take a look at the first line as an example.

```
2 SHIFT (brick2, !{0, -40, 0}, 2);
```

The line starts with a _time expression_.  While there are a couple different forms of time expressions, the simplest form is used here:  number of seconds from the start of the animation to perform the action on the line.  Multiple lines can have the same time expression, and they can overlap (although in the simple example, they do not).

The next part of each line is the animation command.  In this case, it is the `SHIFT` command, which belongs to the group of "linear animation statements," a set of fairly straightforward statements used to move actors around the scene.  (More details on animation statements are provided below.)

After the `SHIFT` command comes the parameters - specific details about what we want `SHIFT` to do.  The first parameter, `brick2`, indicates the name of the Actor that is being animated.

The second parameter, `!{0, -40, 0}`, indicates a point relative to the actor's current position to which it should move.  The `!{}` is how LDRAM indicates that this is a three-dimensional point (set of x-, y-, and z-coordinates). LDRAM uses the same co-ordinate system that LDRAW uses; so in this case, the point in question is no movement in the `x` direction, `-40` in the `y` direction, and no movement in the `z` direction.  To the surprise of some, the movement in the `y` direction is up - negative indicates upward movement, positive indicates downward movement.  Negative in the `x` direction is to the left, and negative in the `z` direction is toward.  (Note that these concepts of "up", "down", "left", "right", "toward" and "away" start to change once you start shifting the camera perspective, but they will work for now).  As a note, the dimensions are expressed in LDRAW-Units (ldu); 1x1 Lego plate is 20 dlu wide, 20 dlu deep, 8 ldu tall (excluding the stud).  The stud itself is a cylinder 12 ldu in diameter and 4 ldu thick.

The final parameter, `2`, is another time expression - it is telling LDRAM over how long a period of time the action should take place.  In this case, the action will take two seconds. 

Finally, there is a `;` to end the statement.

The other `SHIFT` commands follow in the same fashion.

```
10 END;
```
This simply tells LDRAM that the scene ends at the 10-second mark.

So, putting it all together, the LDRAM file reads a scene called "twobricks.mpd."  Nothing happens for two seconds, then `brick2` will rise up in the air (taking 2 seconds to do so), move to the left (again, taking 2 seconds to do so), and then settle down (taking 2 seconds to do so).  For the final two seconds, nothing will again happen, and the scene ends at the 10-second mark.

If an actor has child actors, any transformation applied to the actor as a whole also applies to the sub-actors.  So, if the airplane in the `plane.mpd` file was moving, then the propellers would move with it (as one might expect).  However, it is possible to also move the propellers themselves (for example, to get them rotating).  The following statement would do just that:

```
0 ROTATE (plane::prop1, @{0,0,11520}, 8);
```

Note that to reference a child actor, first reference the parent actor, then a double colon (`::`), then the child actor.  Actors can be nested many levels deep, so this path can continue as far as necessary.

All the numbers you see in these introductory examples are expressed as integers for simplicity's sake, but LDRAM also supports decimals, so events can start at, for example, 2.5 seconds.

One final note before delving into the finer details of the LDRAM language:  Comments in files are strongly encouraged.  LDRAM supports both block-comments and single-line comments:

```
/* This is a block comments.
   It starts with a slash-asterisk and ends with an asterisk-slash
 */
 
//This is a single-line comment.  It starts with two slashes.
```

Because both styles of comments are supported, LDRAM inherently supports either-or-code comments, allowing you two swap between two blocks of code (possibly for evaluation of comparison purposes).

```
//* This is an either-or comment.  Code in this section is not commented out

10 SHIFT(block2, !{0,0,0}, 5);

/*/ Start of the or option.  Code in this section is commented out

10 SHIFT(block2, !{0,0,0}, 5, ABSOLUTE);

//*/
```

To swap which block of code is commented out, add or remove a slash on the first line as necessary

```
/* This is an either-or comment.  Code in this section is commented out

10 SHIFT(block2, !{0,0,0}, 5);

/*/ Start of the or option.  Code in this section is not commented out

10 SHIFT(block2, !{0,0,0}, 5, ABSOLUTE);

//*/
```





## 4. LDRAM Data Types

LDRAM literals come in many types; the examples above show integers and `point`s, but there's more types than that.

### Basic Data Types

LDRAM supports the following basic data types:

| Type    | Literal Examples |
|---------|:---------------:|
| `number` |  `24` or `10.5` |
| `boolean` | `1`  or `0` or `null` or `"Turtles ate my dinner"`.  In LDRAM, `0` and `null` are `false`, anything else is `true`. |
| `object`  | `"I like LDRAM"` or `null` |

> **_NOTE:_**  Note that while `string` literals are supported in LDRAM, there is no specific type for them.  Strings and string manipulation are not a major component of LDRAM programs, and as such they are not called out specifically as a data type.

> **_ALSO NOTE:_** While variable data types are required when defining the formal parameters of a function or a method, they are not required when defining local variables.  LDRAM can infer the type from the value being set.

### Time Expression Literals

Time in LDRAM is expressed as a `number` that is simply the frame count.  However, since time in seconds is a required way to express time (not only is it more natural for humans to think in seconds, it is necessary for aligning video with audio).  Thus, time can be expressed in LDRAM through the use of literal representing either seconds or frames.  Typically, you would use second-counting in most cases; only if you need to be extremely specific about when an action starts or for its duration would you use a frame count.  (What are you doing, adding subliminal messages?)

Internally, LDRAM converts second-counting to frame-counting based on the frame rate, so to correctly correlate fames to seconds you would also have to know the frame rate as well.  Typically, if you are using frame-counting to perform animations, you cannot change the frame rate and expect the same results.  However, by using second-counting, LDRAM automatically takes the frame rate into account and performs calculations as required.

| Type    | Second-counting or frame-counting | Literal Example |
|---------|:---------------------------------:|:---------------:|
| seconds |  second-counting | 	`&{25.3}` |
| minutes-seconds | second-counting | `&{5:12.5}` |
| hours-minutes-seconds | second-counting | `&{1:5:13.3}` |
| frame | frame-counting | `&65` |

Note that, when used as the time reference at the start of a line or as the argument to any of the linear functions, the `&{}` can be omitted for any of the second-counting time expressions.  The `&` can never be omitted for a frame-counting time expression.

Also note that is is possible to specify a frame of, for example, `&45.3`.  In this case, the decimal is simply truncated and the expression is evaluated as 45 frames.  It might not be entirely clear why this would be permitted, but in any of these expressions is it permitted to substitute a variable - so if the expression was `&myFrameCount`, and `myFrameCount` had a value of 45.3, then it would evaluate to 45 frames.  Similarly, it is possible to mix decimals with hours and minutes - `&{1.5:15.25:17.75}` is a valid time expression and evaluates to 6332.75 seconds (one-and-a-half hours plus fifteen-and-a-quarter minutes plus seventeen-and-three-quarter seconds).  It is questionable whether anybody _should_ be doing this, but the language supports it, again mostly for variable conversions.

LDRAM only calcuates positive time, so while negative time statements are syntatically valid, they would result in the LDRAM ignoring whateveer motion would happen in negetive time.

### Component Spatial Orientation Data Types

LDRAM supports special data types specifically geared toward identifying an actor's position and orientation in a 3D space.  We've seen one already in some detail in the examples - the `point` - but others are supported.

| Type | Literal Example | Usage Notes |
|---------|:------------:|-------------|
| `point` | `!{4.0, -5.25, 7.0}` | Used to specify a position in 3D space in `x`, `y`, and `z` co-ordinates.  Often, this is relative to the origin, but it can be used to specify a point relative to _any_ point in 3D space|
| `rotation` | `@{45.0, -270.0, 650}` | Used to indicate rotation of an actor.  The numbers indicate Pitch, Yaw, and Roll (rotation around the `x-`, `y-`, and `z-` axes, respectively) |
| `scale` | `${1.0, 2.0, .75}` | Used to indicate the scaling factor of an actor.  The numbers indicate scaling (stretching) in the `x-`, `y-`, and `z-` dimensions, respectively|

Each of these data types consist of a triplet of numbers representing data in the `x`, `y`, and `z` dimensions.  (As an aside, the `$`, `!`, and `@` cannot be separated from the `{` by a space - they must go together!  There can be a space between the `{` and the numbers, however).

The designations of "Pitch" as rotation around the `x` axis and "Roll" as rotation around the `z` axis are somewhat arbitrary; depending on the orientation of the actor in question, they could easily be reversed.  These designations are used internally only, however, so the more-wordy "Rotation around the *n*-axis" can be used instead.

| Pitch | Yaw | Roll |
|:---------:|:------------:|:-------------:|
|![Pitch - Rotation around the X axis](./doc/pitch.gif) | ![Yaw - Rotation around the Y axis](./doc/yaw.gif) | ![Roll - Rotation around the Z axis](./doc/roll.gif) |

**Table 4.1 - Comparisons of Pitch, Yaw, and Roll**

> **_NOTE:_**  Currently, LDRAM does not support rotation around an arbitrary point (even though you can specify a Rotation Point as part of the *Actor* definition.  Support for this is planned for a future release.  All rotation is relative to the position point of the actor.

### Comprehensive Spatial Orientation Data Types

LDRAM represents each actor's position at any point in time as a matrix.  Encoded in this matrix are the Position, Rotation, and Scale of the actor.  There are two views of this information:  The `t_data` data type and the `matrix` data type.

| Type | Literal Example | Usage Notes |
|------|:---------------:|-------------|
| `t_data` | `<!{8.0, -17.0, 56.0}, @{0.0, 90.0, 0.0}, ${1.0, 1.0, 1.0}>` | Used to specify position, rotation, and scale (The "transformation date" of an actor. |
| `matrix` | `#{8.0, -17.0, 56.0, 0.0, 0.0, 1.0, 0.0, 1.0, 0.0, -1.0, 0.0, 0.0}` | Used to specify position and a scale/rotation matrix of an actor. |

Both of the literal examples above refer to the same spatial orientation; the `t_data` object is more human-readable, in that you can more easily pick out the position, rotation, and scale components of the data.  The `matrix` object, on the other hand, is a more internal representation.  It is, however, how LDRAW expresses spatial orientation of a file.  (Reference the `twobricks.mpd` LDRAW file above; even though LDRAW does not the the `#{}` around the matrix, most of the lines have the format `<Line Type>` `<Color>` `<matrix>` `<Referenced Part>`)

## 5. LDRAM Statements

### Linear Animation Statements

LDRAM supports four basic animation statements.  All statements follow the same format:

| Statement | Actor Reference | Parameter | Duration | Absolute (optional) | Purpose |
| --- | --- | --- | --- | --- | --- |
| SHIFT | *actor* | ``point`` | Time Expression | ABSOLUTE | Used to move an actor to a different location in the scene |
| ROTATE | *actor* | `RotationData` | Time Expression | ABSOLUTE | Used to instruct an actor to twist |
| SCALE | *actor* | `ScaleData` | Time Expression | ABSOLUTE | Used to change the size of an actor |
| TRANSLATE | *actor* | `t_data` or `matrix` | Time Expression | ABSOLUTE | Used to simultaneously manipulate an actor's position, rotation, and size.|

**Table 5.1 Description of linear transformation statements**

The `ABSOLUTE` parameter is used to indicate whether the indicated position / rotation / scale is the actual orientation in the scene that the actor should assume, or if it is relative to the current orientation of the actor.  For example, a `SHIFT` to position `!{0,0,0}` that is `ABSOLUTE` would move the actor to the world origin, whereas a `SHIFT` to position `!{0,0,0}` that is **not** `ABSOLUTE` would not move the actor at all, as the relative position would be the same as the starting position!

These statements are *linear* in that for each frame of their duration the transformation is made in equal incremental amount.  So, for example, at 30 frames per second, if an object was to rotate 90 degrees around the x-axis in 1 second, it would rotate 3 degrees per frame.  (3 degrees / frame * 30 frames / second * 1 second / rotation = 90 degrees / rotation).

All basic animation statements support an even happening in "no time" - this is, instantaneously.  If the duration is expressed as `0`, it will default to happening in a single frame. Not only does this prevent a divide-by-zero type error, it makes it more readable that the entire transformation should take place all at once.  These types of statements are often found when setting up the camera at the beginning of a scene.

### Visibility Animation Statements

LDRAM supports adjusting the visibility of actors throught the `HIDE` and `SHOW` statementes.

| Statement | Actor Reference | Duration | Purpose | 
| --- | --- | --- | --- | 
| HIDE | *actor* | Time Expression | Used to make an actor invisible |
| SHOW | *actor* | Time Expression | Used to make an actor visible |

**Table 5.2 Description of visibility statements**

While both `HIDE` and `SHOW` take a duration, it is only implemented for actors in image scenes.  An alpha mask is applied to the actor, calculated in a liner fashion, that would cause the actor to fade in (`SHOW`) or out (`HIDE`).  For LDRAW scenes, the visibility is set instantaneously (duration is treated as a single frame).

> **_NOTE:_**  Implementation of these statements as linear (fading) animations for LDRAW scenes is a planned feature; however, as of now it depends on the abilities of the utilities used to transform LDRAW files to POV-RAY files.  Native implementation of this in LDRAM is desirable, but the future for this should be considered indeterminate.

### The `ADD` Statement (and Actor Contexts)

Meriting its own section not because of any supreme importance but rather because there is no other statement quite like it, the `ADD` statement is used to manage an Actor's *context*; that is, what Actor it is a child of.

| Statement | Actor Reference | New Parent | New Name |Purpose | 
| --- | --- | --- | --- |  --- | 
| ADD | *actor* | *actor* | name | Used to add a child Actor to a parent |

**Table 5.3 Description of the `ADD` statement**

While the usefulness of this statement may not be obvious at first, it becomes quite clear once more advanced scenes are described.  Before getting into a specific example, a note about Actor contexts are appropriate.  As seen above, an actor can have multiple pieces (and even child actors).  Each of these pieces express their position and orientation relative to the parent actor.  Thus, when a plane with propellers is moved, the propellers automatically move with it, because their position relative to the plane does not change - the only thing that changes is the plane's position in the scene.  This set of relative co-ordinates is known as the Actor's *context*, and is a much easier way to manipulate Actors than specifying universal co-ordinates for each actor.

So why is it important to change an actor's context?  Consider the following example:  A Glass is on a Tray on a Table.  The Butler picks up the Tray and walks to the Party Guest, who takes the Glass from the Tray, hold it in their hand, then turns it upside down..  Now, consider the contexts for the Glass (which is an a actor).  It starts in the context of the Tray, so that when the Butler piks up the Tray, the Glass moves with it.  But once the Party Guest picks it from the Tray, it switches context from the Tray to the Party Guest.  (More specifically, the Party Guest's Hand.)  The statement to do this might look like this:

```
25 ADD (Butler::Hand::Tray::Glass, PartyGoer::Hand, Wine);
```

This tells LDRAM that, at second 25 in the scene, take the Butler's Hand's Tray's Glass and add it to the PartyGoer's Hand (renaming it "Wine" in the process).  Now the Glass would be referenced by `PartyGoer::Hand::Wine`

Now, when the following statement is encountered:

```
26 ROTATE(PartyGoer::Hand, @{0, 0, 180}, 1);
```

The PartyGoer's Hand will rotate, along with everything in it.  Since this now includes the Wine (nee Glass), the wine glass is turned upside down.  (Was it poisoned?  Was it empty to start with?  Ours not to wonder why; we're just providing the animation).

> **_NOTE:_**  LDRAM has reserved the `COLOR` and `REMOVE` statements, but there is no implementation for them.  They may be implemented in a future release.  Lest you wonder why you can `ADD` but not `REMOVE`, it should be noted that `ADD`ing an Actor as a child of another actor also `REMOVE`s that actor for its original parent actor.  Since all actors are children of the `SCENE`, it is always possible to do a `REMOVE` simply by `ADD`ing the actor to the `SCENE`.

## 6. Functions and Modules

LDRAM supports defining and calling functions.  _Functions_ take some input parameters and return a value based on those parameters.

### Defining Functions

A function is defined using the `@function` keyword, followed by its return type, function name, and list of parameters.

```
@function number linearPosition(number start, number end, number duration, number elapsed) {
   number delta = (end-start)/duration;
   number retVal = (delta * elapsed) + start;
   return retVal;
}
```

**Figure 6.1 - A Function that calculates a Linear Position**

Functions assign values to variables using the `=` operator.  The type of the variable may also be specified.
Functions return a value using the `return` statement.

#### Flow Control statements

LDARM supports the following control statements:

| Statement      | form                                | purpose                                                      |
| -------------- | ----------------------------------- | ------------------------------------------------------------ |
| `while`        | `while ( condition) { ... }`        | So long as the condition is `true,` execute the statements in the braces. |
| `do`...`while` | `do { ... } while (condition )`     | Execute the statements in the braces until the condition is `false`.  Similar to `while`, except the statements are guaranteed to be executed at least once. |
| `if`...`else`  | `if (condition ) {...} else {...} ` | If the condition is `true`, execute the statements in the first set of braces.  Optionally, execute the statements in the second set of braces if the condition was not `true`.  The `else` and the second set of braces are optional. |

> **_NOTE:_**  Unlike programming languages such as C or Java, the braces associated with these statements are not optional.

> **_ALSO NOTE:_**  Unlike programming languages such as C or Java, LDRAM does not include a `for` statement.

#### Conditions and Comparisons

When defining the comparisons used in the control statements, the following comparisons are possible:

| Comparison operator | form    | purpose                                            |
| ------------------- | ------- | -------------------------------------------------- |
| `<`                 | `a < b`  | `true` if `a` is less than `b`; `false` otherwise. |
| `>`                 | `a > b`  | `true` if `a` is greater than than `b`; `false` otherwise. |
| `<=`                | `a <= b` | `true` if `a` is less than or equal to `b`; `false` otherwise. |
| `>=`                | `a >= b` | `true` if `a` is greater than or equals `b`; `false` otherwise. |
| `==`, `=`           | `a == b` | `true` if `a` is equal to `b`; `false` otherwise. |
| `<>`, `!=`          | `a <> b` | `true` if `a` is not equal to `b`; `false` otherwise. |
| `AND`, `&&`         | `a AND b` | `true` if `a` is `true` and `b` is `true`; `false` otherwise. |
| `OR`, `||`          | `a OR b` | `true` if either `a` or `b` are `true`; `false` otherwise. |
| `XOR`               | `a XOR b` | `true` if one and only one of `a` or `b` are `true`; `false` otherwise. |

**Table 6.2 - Binary Comparison operators**

> **_NOTE:_**  There are optional forms for the And, Or, Equals and Not Equals comperison operators.  Because LDRAM does not allow variable assignments in conditional checks or conditional checks outside of control statement conditions, there is no ambiguity as to the purpose of the `=` operator, so it can be used in either place.

#### Mathematical Operations

The following mathematical operations are supported:

| Comparison operator | form    | purpose                                            |
| ------------------- | ------- | -------------------------------------------------- |
| `+`                 | `a + b` | Adds `b` to `a` |
| `-`                 | `a - b` | Subtracts `b` from `a` |
| `*`                 | `a * b` | Multiplication; adds `b` to itself `a` times. |
| `/`                 | `a / b` | Division: `a` divided by `b` |
| `%`                 | `a % b` | Modulus; returns the remainder when `a` is divided by `b` |
| `^`                 | `a ^ b` | Exponentiation:  `a` raised to the power of `b` (`a` multiplied by itself `b` times`) |

**Table 6.3 - Arithmatic functions**

All calculations except for the `modulus` operation are decimal calculations; `a / b` will result in a decimal even if `a` and `b` are both integers.  Order of operations is Exponentiation, Multiplication/Division/Modulus, and the Addition/Subtraction left-to-right, but this can be changed by grouping expressions with parentheses.  So, for examples,

```
5+7*4
```
would equal `33`, whereas
```
(5+7)*4
```
would equal `45`.  

Within the Multiplication/Division/Modulus and Addition/Subtraction, statements are evaluated left-to-right.  (for example, addition is not given a higher priority than subtraction).  Thus,

```
5-7+3
```
equals 1 (not -5).

Here is an example of a more complex function.  Note that the use of parentheses is not strictly necessary, but they are included for increased readability.

```
@function number accelerationPosition(
        number start,
        number limit,
        number duration,
        number elapsed,
        number initialVelocity,
        number acceleration) {
   number result = start + (initialVelocity * elapsed) + (elapsed^2 * acceleration)/2;
   if(result - start > limit - start){
       return limit;
   }
   return result;
}

```

**Figure 6.4 - A Function that calculates Position as a function of acceleration until it hits a stopping point**

### Grouping Functions into a Module

A *Module* is a related collection of functions.  A Module is defined using the `@module` keyword.  Here are the functions defined above grouped together in a module.

```
@module Falling {

   @function decimal linearPosition(decimal start, decimal end, decimal duration, decimal elapsed) {
       decimal delta = (end-start)/duration;
       decimal retVal = (delta * elapsed) + start;
       return retVal;
   }
   
    @function number accelerationPosition(
            number start,
            number limit,
            number duration,
            number elapsed,
            number initialVelocity,
            number acceleration) {
       number result = start + (initialVelocity * elapsed) + (elapsed^2 * acceleration)/2;
       if(result - start > limit - start){
           return limit;
       }
       return result;
    }
}
```

**Figure 6.5 - The Falling Module**

When referring to a function in a module, use the syntax `moduleName`.`functionName`

### Including Module files into a Scene

While modules and functions can be included directly in an `.ldram` file, they are often stored in other files so that they can be reused across multiple scenes.  To include a file, use the `#USE` statement at the start of the file.

```
#SCENE "galileo.mpd";
#USE "falling.ldramod";
```

### The `TRANSFORM` Statement

In order to make use of functions in the LDRAM commands, the `TRANSFORM` statement is used.

| Statement | Actor Reference | Fucntion Call | Duration |Purpose |
| --- | --- | --- | --- |  --- |
| `TRANSFORM` | *actor* | `@[module].function([paramters])` | Time expression | Used to invoke a function |

The functions called by the `TRANSFORM` statement are special functions.  They are restricted to returning either `t_data` or `matrix` data types.  However, they receive additional parameters from the `TRANSFORM` statement that do not need to be declared in their formal parameter list; they are injected directly into the context of the function itself.

| Injected parameter name | contents of the parameter |
| ----------------------- | ------------------------- |
| `actor` | The actor specified in the `TRANSFORM` statement. |
| `time` | The current frame in the movie. |
| `ordinal` | The ordinary frame in the tramsformation.  That is, if this is the first frame, this variable will have a value of `1`.  The second frame will have a value of `2`, and the last frame would have a value of the duration of the `TRANSFORM` statement. |
| `startTime` | The frame in the movie at which the transformation starts. |
| `endTime` | The frame in the movie at which the transformation ends. |
| `this_function` | A reference to the function itself. |

**Table 6.6 - Injected Function Parameters**

When invoked by the `TRANSFORM` statement, the function is called for every frame that the `TRANSFORMATION` spans.  Thus, the only injected values that vary between function calls is the `ordinal` and the `time` values.

The `actor` and `this_function` variables are of type `object`.  Full documentation of the methods supported by those functions is forthcoming, but the important methods are `dataAt(number)` for the `actor`, which returns the `t_data` for that object at the specified frame, and `debug(object)` and `debugObjectValue(object)` for `this_function`, which prints either a message (`debug`) or the value of an object (`debugObjectValue`) to the console.  Note that the parameter to `debugObjectValue` should be of type string, naming the object whose value should be printed. 

Since functions called by the `TRANSFORM` statement are special, it is recommended that their names start with `T_` so that they can be identified.

Adding some `T_`functions into the module results in the following.

```
@module Falling {

   @function number linearPosition(number start, number end, number duration, number elapsed) {
       number delta = (end-start)/duration;
       number retVal = (delta * elapsed) + start;
       return retVal;
   }
   
   @function number accelerationPosition(number start, number limit, number duration, number elapsed, number initialVelocity, number acceleration) {
       number result = start + (initialVelocity * elapsed) + (elapsed^2 * acceleration)/2;
       if(result - start > limit - start){
           return limit;
       }
       return result;
   }
   
   @function t_data T_LinearDrop(number endpoint) {
       t_data startTransformation = actor.dataAt(&startTime-1);
       point startPosition = startTransformation.getPosition();
       number startY = startPosition.getY();
       number duration = endTime - startTime;
   
       number deltaPosition = (endpoint - startY)/duration;
       number shift = deltaPosition * ordinal;
       number currentY = shift + startY;
   
       point newPosition = !{
               startPosition.getX(),
               currentY,
               startPosition.getZ()};
               
       return <newPosition, startTransformation.getRotation(), startTransformation.getScale()>;
   }

   @function t_data T_AcceleratedDrop(number limit, number accelerationDueToGravity) {
       t_data startTransformation = actor.dataAt(&startTime-1);
       point startPosition = startTransformation.getPosition();
       number startY = startPosition.getY();
   
       number currentY = startY + (0 * ordinal) + (ordinal^2 * accelerationDueToGravity)/2;
       if(currentY - startY > limit - startY){
           currentY = limit;
       }
           
       point newPosition = !{
               startPosition.getX(),
               currentY,
               startPosition.getZ()};
               
       return <newPosition, startTransformation.getRotation(), startTransformation.getScale()>;
   }
}
```

**Figure 6.7 - Complete falling.ldramod file**

> **_NOTE:_**  Due to a current bug, a function cannot call another function.  This will be resolved in a future release, but in the interim, the `T_` functions simply perform the same calculations as the non-`T_` functions.

To use these functions, call the `TRANSFORM` statement on some actors.  Assuming we have a scene with the `feather` and `apple` actors starting at position -630:

```
0 LDRAM NAME apple
1 4 19.072 -630 -90.266 -0.5 -0.86603 0 -0.86602 0.5 0 0 0 -1 33051.dat
0 LDRAM NAME feather
1 1 -25 -630 -79.278 0 -0.86602 -0.5 -1 0 0 0 0.5 -0.86603 87693.dat
```
**Figure 6.8 - Scene containing and apple and a feather (snippet)**

The following lines can be used to invoke the falling functions.

```
9 TRANSFORM(feather, @Falling.T_LinearDrop(-8.856), &46);
9 TRANSFORM(apple, @Falling.T_AcceleratedDrop(-10.928, 263/450), 2);
```
**Figure 6.9 - LDRAM Transformation calling functions to move the feather and the apple (snippet)**

In the first function, the feather falls at a constant rate from its starting position to the Y-coordinate -8.856 (so that it rests on the ground; sue to the thickness of the feather and the thickness of the ground, it is not quite 0).  This linear drop occurs in 46 frames.

The second function takes the apple and has it fall from its starting position to the Y-coordinate -10.928 (again, taking the thickness of the apple and the ground into account, the apple will come to rest on the ground).  This function will be called for 2 seconds (60 frames at 30 frames per second), but due to how the function is written, any result that would put the apple lower than the ground returns the ground-level instead.  This falling is not linear, however, it will accelerate at a rate of 263/450 ldu/frame^2  (Assuming a Lego minifigure would scale to 5.5 feet tall, and that the movie is running at a rate or 30 frames per second, this rate is equivalent to 9.81 m/s^2, the acceleration due to gravity on Earth).  Crunching the numbers, the apple will reach its ground limit at 46 frames, and no motion will occur for the remaining 14 frames of the function's 2-second span.

Both the apple and feather start falling at the same time; thus, even though the feather jumps out to a head start, the apple will accelerate and catch up, so that the feather and the apple hit the ground at the same time.  Here's the output of such a scene (with some interesting camera work; camera work will be discussed in a later section).

![Gravity Check](./doc/gravitycheck.gif)
**Clip 6.10 - Gravity Check**

## 7. Methods and Classes

In addition to functions, LDRAM also supports defining _methods_.  Often, these two terms are used interchangeably by programmers, but LDRAM does differentiate between the two.  In LDRAM, a *function* is a set of logic that returns a value, whereas a *method* is a set of animation steps.  Animation statements are not callable from a function - you cannot use a function to make something move.  However, you can use a function to calculate where something should move to or to describe its motion while moving.  In short, a function is called for its return value, while a method is called for the side effects it produces.

> **_NOTE:_** An expanded section on classes is forthcoming, as implementation is currently very rudimentary.   While the language does support them, they should be considered a future enhancement.

## 8. The LDRAM Camera

While it may seem a simple concept, the LDRAM camera is actually a very complex entity.  The camera is the viewer's eyes, how they see the scene, and moving the camera in particular ways impacts how the story is told.

In LDRAM, the camera is a special actor.  It is provided in every LDRAM scene and can be manipulated through the `SHIFT`, `ROTATE`, `TRANSLATE`, and `TRANSFORM` statements.  (Technically, it can also be manipulated through the `SCALE` statement; however, scaling the camera has no effect.)  Unlike other actors, however, the camera has a _position_ as well as a _direction_.  To accommodate this,  the camera actor is not accessed directly.  Instead, the individual aspects of the camera are manipulated through LDRAM statements.  There are multiple ways to move the camera, however, so there are more than just two components to interact with.

At the start of the scene, and unless otherwise specified, the camera defaults to the LDRAW default camera position.  The LDRAW camera position has the camera looking that the center of the model in the scene.  (This may not may not be the co-ordinates 0,0,0, depending on whether or not the model is centered.)  The camera's position is as if on a sphere centered around the model center,  at positioned at 30 degrees of longitude and 45 degrees of latitude.  The radius of the sphere is calculated based on the size of the model, such that the camera will be positioned far enough away that the entire model is visible in the field of view.

You can adjust the default position of the camera through rotating the `CAMERA_GLOBE` actor access.  The first parameter is degrees longitude, the second is degrees latitude, and the third is degrees camera roll.

This method of adjusting the camera is adequate for taking snapshots of models (the original design of LDRAW); however, it is difficult to work with when creating movie scenes.  Instead, using the `CAMERA` and `CAMERA_LOOKAT` actor access are recommended.  While you can switch between the two paradigms in an individual scene, it is not recommended, as LDRAM does not calculate the original camera position from the default `CAMERA_GLOBE` co-ordinates.

Note that rotating the `CAMERA` is the same as rotating the `CAMERA_LOOKAT` and vice-versa.

Here again is the gravity check example from section 6, presented again to now discuss the camera work.

![Gravity Check](./doc/gravitycheck.gif)
**Clip 8.1 - Gravity Check (reprise)**

Here is the complete `.ldram` file used to create the scene.

```
#SCENE "galileo.mpd";
#USE "falling.ldramod";

0 SHIFT(CAMERA, !{0, -632, -375}, 0, ABSOLUTE);
0 SHIFT(CAMERA_LOOKAT, !{0, -632, 0}, 0, ABSOLUTE);
1 SHIFT(CAMERA_LOOKAT, !{0, 0, -96}, 2.5, ABSOLUTE);
3.5 SHIFT(CAMERA_LOOKAT, !{0, -632, 0}, 2.5, ABSOLUTE);
6 SHIFT(CAMERA, !{0, -340, -1067}, 2, ABSOLUTE);
6 SHIFT(CAMERA_LOOKAT, !{0, -340, -50}, 2, ABSOLUTE);
8 TRANSFORM(feather, @Falling.T_LinearDrop(-8.856), &46);
8 TRANSFORM(apple, @Falling.T_AcceleratedDrop(-10.928, 263/450), 2);
10 SHIFT(CAMERA_LOOKAT, !{0, 0, -96}, 1, ABSOLUTE);
10 SHIFT(CAMERA, !{0, -100, -150}, 1, ABSOLUTE);
12.5 END;
```
**Figure 8.2 - GravityCheck.ldram**

At the start of the scene, the `CAMERA` and `CAMERA_LOOKAT` are positioned such that the view is on Galileo.  At second `1`, the `CAMERA_LOOKAT` starts to move to the base of the tower, taking 2.5 seconds to complete the move.  This has the visual effect of rotating the camera down.  Note that this could also be achieved by calling `ROTATE` on the `CAMERA` if the specific pitch were known / calculated; however, since the target look-at point is known, it makes more sense to `SHIFT` the `CAMERA_LOOKAT`.  After the camera has looked down,  a corresponding `SHIFT` of the `CAMERA_LOOKAT` returns it to its starting position.

Starting at second `6`, the `CAMERA` and `CAMERA_LOOKAT` position are both shifted over a period of 2 seconds so that Galileo, the tower, and the ground are in the field of view, creating the zooming-out effect.

> **_NOTE_**: The specific positions of the `CAMERA` and `CAMERA_LOOKAT` were calculated through a process called _camera blocking_, which takes the desired bounding points and calculates the positions from them.  Native LDRAM support for this is planned for a future release.

Finally, after the feather and the apple have hit the ground, the `CAMERA_LOOKAT` and `CAMERA` are again shifted to show those actors close up, creating the zooming-in effect.  This time, the shift is over a period of 1 second, so the perceived motion of the camera is faster.

#### Rotating the camera

While most of the time it makes sense to `SHIFT` the `CAMERA` and `CAMERA_LOOKAT` points, in a few cases it makes more sense to rotate / rotate around those points.

For example, this scene shows the camera position rotating 360 degrees, surveying all the items in its immediate environment.

![Rotating the Camera Poistion](./doc/rotateposition.gif)
**Clip 8.3 - Rotating the Camera Position**

And this example shows the camera look-at being rotated, effectively rotating the camera around the point of focus.

![Rotating the Camera Poistion](./doc/rotatelookat.gif)
**Clip 8.4 - Rotating the Camera Look-at**



## 10. Known Bugs and Planned Enhancements



### Bugs

* When in a function, a negative number before a subtraction without spaces between the number and the minus sign is treated as a positive number.  For example, `-8-someValue` is evaluated as `8-someValue`, but `-8 - someValue` is handled correctly.
* Functions cannot call other fuctions.

### Planned Enhancements

* Support for `true` and `false` keywords

* Literals for remaining LDRAW composite data types.  Suggested literal formats:

  | Type          | Literal                         |
  | ------------- | ------------------------------- |
  | Line          | `/<point, point>`               |
  | Optional Line | `%<point, point, point, point>` |
  | Triangle      | `^<point, point, point>`        |
  | Quadrilateral | `+<point, point, point, point>` |

* Support for camera blocking.  Suggested new command:

* ```
  TE CAMERA_BLOCKING(triangle, TE);
  ```

  This command would use the triangle specified to calculate the camera position in the following manner:

  ```
  Take the coordinates of the triangle as Upper-Left, Upper-Right, and Lower-Right (UL, UR, and LL).  Co-ordinates are considered world co-ordinates; they are in the context of the scene.
  The Camera look-at position is calculated as the mid-point of the Upper-Left and Lower-Right points.
  The distance from that point to the camera is calculated by taking the image aspect ratio (IAR) and the camera field-of-view angle (CVA) into account.  If the aspect ratio of the quadrilateral implied by the specified triangle (|[UR-UL]/[LR-UR]|) is narrower (less than) than the IAR, the Image Width is used (meaning the points of the specified triangle will be along the top and bottom of the screen.)  Otherwise, the width of the specified triangle is used (distance between UL and UR points, and meaning the specified points will be on the left and right sides of the screen).  The distance to the camera is calculated by taking 1/2 the calculated width and dividing by arctan of 1/2 the CVA.
  Directional vectors are calculated from the center point (the camera look-at point) and the Lower- and Upper- Right points.  The Cross Product of these two vectors is calculated to obtain a directional vector normal to the plane of the triangle. (Lower crossed with Upper in that order, following the right-hand rule, so that the direction of the resulting vector is on the correct side of the plane.)  The magnitude of this vector is obtained (distance between it and the origin), and the x-, y-, and z- coordinates are also obtained.  The x-, y-, and z-coordinates are then scaled by the distance-to-camera/direction-vector-magnutude, and the resulting x-, y- and z-coordinates are shifted by the look-at poistion.  The resulting coordinates are used as the camera position.
  The statement would then apply a SHIFT to both the camera-lookat and camera position to arrive at the calculated locations over the specified time.
  
  Note that this logic was already implemented in a side-utility for the GravityCheck example; native implementation relies on adding new statement and datatypes so it can be used in LDRAM.
  ```

* Add Support to `SHIFT`, `ROTATE`, `SCALE`, and `TRANSLATE` statements so that they can call functions.  Unlike the `TRANSFORM` statement, which returns a final position at each frame, the returned values to these values would be treaded as deltas.

* Include `EOS` as a time expression, which is evaluates to the last frame.

* Enhanced support for Classes and Methods.
