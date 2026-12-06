# ExplicitInitializationCheck auto-fix coverage

Removes the `= <default>` initializer (`= 0` / numeric-zero notations / `= null` / `= false` /
`'\0'`) from a declaration. Structural characters (`=`/`;`/`,`) inside a comment, string, or char
literal are ignored, and a declaration that continues a multi-line comment is still fixed.

The declaration may wrap anywhere: before or after the `=`, before the value's `;` or `,`, or with
the type and the name on separate lines. The removed span collapses so the declarator ends at its
name (`int x =` / `0;` becomes `int x;`, and `int x = 0` / `, y;` becomes `int x, y;`). Lines before
the name and after the `;` or `,` stay as they are.

## Supported (auto-fixable)

Comments inside the removed span are kept:

| Comment | Result |
| --- | --- |
| Block comment (`int x = /* c */ 0;`, `int x /* c */` / `= 0;`) | Kept after the name, in source order, one space apart: `int x /* c */;` |
| Block comment spanning lines (`int x = 0 /* a` / `b */;`) | Kept verbatim, line break included: `int x /* a` / `b */;` |
| Line comment (`int x = // c` / `0;`) | Moved to the end of the line holding the `;` or `,`: `int x; // c`. Ahead of a line comment already there (`int x; // c // d`), after a block comment or code already there (`int x; /* d */ // c`, `int x; int y; // c`) |

Code after the declaration (a later initializer, a constructor, a method nothing earlier calls)
never blocks the fix, and neither does static code above an instance field or instance code above a
static field. Code above the field that provably cannot write it does not block the fix either: a
read of it, a write to another field (`super.count`, or a same-file class that extends nothing:
`Holder.count`), a local or parameter shadowing it, a write inside a comment, a call to a private,
static or final method that does not write it, a lambda, method reference or anonymous class that
does not write it, a call outside the file that cannot reach the field
(`private final StringBuilder log = new StringBuilder();` above `private boolean loaded = false;`),
and, for a private field, a call outside the file or to an overridable method when no non-private
method or constructor of the file writes the field
(`private static final Logger LOG = Logger.getLogger("x");` above `private static int count = 0;`,
with only a private `reset()` writing it). A name spelled with a unicode escape for its first letter
counts as the name it spells.

## Not supported

| Pattern | Reason |
| --- | --- |
| Non-default value (incl. a char/string value containing `;`/`,`/`=`) | Only default-value initializers are removed |
| A field initializer or initializer block above the field (or an earlier variable of the same declaration) assigns, increments or compound-assigns it, bare or through `this`, `Outer.this` or the class's own name, or calls a same-file method, or creates a lambda, method reference or anonymous class, that does (directly or through further calls), or constructs a same-file class whose constructors, initializers, instance methods or same-file superclass do. A call the language makes implicitly counts too: `iterator`, `hasNext` and `next` for a for-each loop, `close` for a resource, `toString` for a `+` or `+=` with an operand that is not a literal, a string literal in it or not | Code that runs before the initializer writes the field, so removing the initializer would keep that value instead of resetting it |
| A `+` or `+=` above the field with an operand that is not a literal, where a `toString` of the file writes the field: `private String text = "", label = text += this;`, or `private final String label = PREFIX + this;` with no string literal in it | Same. The operands' types are not resolved, so any such `+` may be a string concatenation that calls `toString`; one whose operands are all literals (`1 + 2`, `text += "y"`) calls nothing |
| A write above the field through a qualifier that may be the same object: a variable (`self.count`), a call result (`holder().count`), a cast (`((Child) this).count`), a type that extends another class or shares its name with the field's class, or `super` (`super.count`, `Sub.super.count`) anywhere but the field's own class body | Same |
| A static field whose class creates an instance of itself above it (a singleton, a record constant, an enum's constants) whose constructor, instance initializer, instance field initializer or instance method writes it, including through a same-file subclass (`static final Base DEFAULT = new Sub();`) | Same |
| An instance field of a class whose superclass is in the file, where that superclass's constructor, instance initializers, instance methods or what they reach write it (`if (this instanceof Child child) child.count = 5;`) | The superclass constructor runs before the field's initializer |
| A static field above which code refers to another same-file type (`Holder.seed`, `Other.A`) whose static initializer, static field initializer or enum constants write it, or whose same-file superclass's or superinterface's do; also a static field whose own class extends or implements a same-file type whose static initialization writes it | Referring to the type may run its initialization first, and a class's supertypes are initialized before it |
| An instance field of a class with a supertype other than `Object` (an `extends` clause, an anonymous class, an enum, an enum constant's body) where a non-private, non-static method of the class writes it, a final one included, or one in an enum constant's body | The superclass constructor may call it before the field's initializer runs |
| A non-private field above which code calls a same-file method a subclass may override (non-private, non-static and non-final, in a class that is not final, an enum with constant bodies, or an interface), even one that does not write it | An override may write the field |
| A private field above which code calls a same-file method a subclass may override, or a private static field above which code calls code outside the file, where a non-private method or constructor of any type in the file (or what it reaches) writes the field (`static final Widget DEFAULT = WidgetFactory.create();` above `private static int created = 0;` with `public Widget() { ++created; }`) | Code outside the file, or the override, can call that method or constructor |
| Code above the field calls code outside the file while `this` escapes to it (`String.valueOf(this)`, an inherited method such as `getName()`, or a superclass outside the file that the class constructs itself through, which every enum with constants does) | The fixer cannot see what that code does with the instance |
| A non-private static field above which code calls code outside the file (`static boolean headless = Boolean.getBoolean("x");` above `static int count = 0;`) or reads a member through a name the file declares neither as a type nor as a variable (`static final int LIMIT = Config.limit;`). Creating a plain `Object` or an array does not count | The fixer cannot see whether that code writes the field |
| A call counts as leaving the file unless the file shows where it goes: a bare, `this.` or `Outer.this.` call where the class and every type it extends or implements are in the file (`Object`, and the implicit `Enum` and `Record`, are fine) and declare the method, or a call through a same-file type's name. A call through a variable, a call result or a type outside the file, `super.m()` when the superclass is outside the file, and a statically imported method count as leaving it, even when the file declares a method of that name | The file alone cannot show which method runs |
| Code above the field calls a method that has the same name as a same-file method writing the field, even when the call goes to another class or overload | Calls are matched by name only, without types |
| A non-private instance field of a class that is not final, whose superclass outside the file calls an overridable method from its constructor, where a subclass in another file overrides that method to write the field (`class Panel extends JPanel { protected int theme = 0; }`, with `DarkPanel extends Panel` overriding `updateUI()` to set `theme = 2`) | Not detected: the fixer cannot see the subclass or which methods the superclass constructor calls, and skipping every such field would block most fixes |
| A superclass constructor outside the file that writes a subclass's field through a cast | Not detected: the fixer cannot see that code |
| A file where a unicode escape continues a name (`co`, then the escaped `u`, then `nt`) | Checkstyle's lexer splits such a name into separate tokens, so the fixer cannot tell what the code writes and skips every field of the file |
| A line comment inside the removed span when the line holding the `;` or `,` ends inside a block comment or a text block (`int x = // c` / `0; /* d` / `e */`) | Moving the comment there would put it inside the open comment or text block |
| The name at the reported column is not the variable the violation quotes (`retries` where the event reported `timeout`, after a merge put another declarator first; also a longer or shorter name, or no name), or it no longer has an initializer | A sibling fix rebuilt the line under the event, so removing the initializer there would drop another variable's value |

Part of [auto-fix coverage](../auto-fix-coverage.md).