import java.lang.foreign.Arena;
import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.ValueLayout;
import java.lang.invoke.MethodHandle;

public class JEP454 {

    public static void main(String[] args) throws Throwable {
        Linker linker = Linker.nativeLinker();

        // procura a função da libc "strlcat"
        var symbol = linker.defaultLookup().find("strlcat").orElseThrow();

        ///
        /// ```c
        /// Function: size_t strlcat (char *restrict to, const char *restrict from,
        /// size_t size)
        /// ```
        /// [strlcat](https://sourceware.org/glibc/manual/latest/html_mono/libc.html#index-strlcat)
        ///
        MethodHandle strlcat = linker.downcallHandle(symbol,
                FunctionDescriptor.of(
                        ValueLayout.JAVA_LONG, // retorno
                        ValueLayout.ADDRESS, // primeiro parametro da função
                        ValueLayout.ADDRESS, // segundo parametro da função
                        ValueLayout.JAVA_LONG // terceiro parametro da função
                ));

        final long tamanhoBuffer = 1024;

        try (Arena arena = Arena.ofConfined()) {
            MemorySegment stringDestino = arena.allocate(tamanhoBuffer);// Alocando tamanhoBuffer para ter espaço
            // para expansão na hora do concat, usando o
            // allocateFrom(String) o resultado não estava
            // sendo o desejado, e sim apenas a string
            // original
            stringDestino.setString(0, "Hello ");

            MemorySegment StringFonte = arena.allocateFrom("World");

            long result = (long) strlcat.invokeExact(stringDestino, StringFonte, tamanhoBuffer);

            System.out.printf("Tamanho da String concatenada %d\n", result);

            final String concatResult = stringDestino.getString(0);

            System.out.printf("String resultante '%s'\n", concatResult);
        }

    }

}
