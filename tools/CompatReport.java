// Compatibility report for the NTM: Space -> NTM: Extended port.
//
// usage: java CompatReport <addon.jar> <extended.jar> <ntm-ce-dev.jar>
//
// Prints every com/hbm/** class referenced by the addon jar that is provided neither by the addon
// itself nor by the installed Extended jar, together with the classes that reference it.
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.FieldVisitor;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

import java.io.InputStream;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * Reports com/hbm/** classes referenced by the addon's bundled CE compatibility classes that are
 * provided neither by the addon jar nor by the installed HBM's NTM Extended jar.
 *
 * Such a reference is a landmine: it only blows up at runtime with NoClassDefFoundError, exactly
 * like the missing com/hbm/inventory/FluidContainerRegistry did when filling the launch pad.
 *
 * usage: java CompatReport <addon.jar> <extended.jar> <ce-dev.jar>
 */
public class CompatReport {

    private static final Pattern CLASS_IN_DESC = Pattern.compile("L(com/hbm/[A-Za-z0-9_$/]+);");

    public static void main(String[] args) throws Exception {
        Set<String> addon = entryNames(new ZipFile(args[0]));
        Set<String> extended = entryNames(new ZipFile(args[1]));
        Set<String> ce = entryNames(new ZipFile(args[2]));

        java.util.Map<String, Set<String>> referrers = new java.util.HashMap<>();
        Set<String> missing = new TreeSet<>();
        Set<String> missingInCe = new TreeSet<>();

        try (ZipFile zip = new ZipFile(args[0])) {
            for (Enumeration<? extends ZipEntry> en = zip.entries(); en.hasMoreElements(); ) {
                ZipEntry entry = en.nextElement();
                String name = entry.getName();
                if (!name.endsWith(".class")) {
                    continue;
                }

                final Set<String> refs = new HashSet<>();
                final String[] self = new String[1];
                ClassReader reader = new ClassReader(readFully(zip.getInputStream(entry)));
                reader.accept(new ClassVisitor(Opcodes.ASM9) {
                    @Override
                    public void visit(int version, int access, String className, String signature, String superName, String[] interfaces) {
                        self[0] = className;
                        if (superName != null) refs.add(superName);
                        if (interfaces != null) {
                            for (String itf : interfaces) refs.add(itf);
                        }
                    }

                    @Override
                    public FieldVisitor visitField(int access, String fieldName, String descriptor, String signature, Object value) {
                        collectFromDescriptor(descriptor, refs);
                        return null;
                    }

                    @Override
                    public MethodVisitor visitMethod(int access, String methodName, String descriptor, String signature, String[] exceptions) {
                        collectFromDescriptor(descriptor, refs);
                        return new MethodVisitor(Opcodes.ASM9) {
                            @Override
                            public void visitTypeInsn(int opcode, String type) {
                                refs.add(type);
                            }

                            @Override
                            public void visitFieldInsn(int opcode, String owner, String fName, String fDesc) {
                                refs.add(owner);
                                collectFromDescriptor(fDesc, refs);
                            }

                            @Override
                            public void visitMethodInsn(int opcode, String owner, String mName, String mDesc, boolean itf) {
                                refs.add(owner);
                                collectFromDescriptor(mDesc, refs);
                            }
                        };
                    }
                }, ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);

                for (String ref : refs) {
                    if (!ref.startsWith("com/hbm/")) {
                        continue;
                    }
                    if (addon.contains(ref + ".class") || addon.contains(ref)) {
                        continue;
                    }
                    if (extended.contains(ref + ".class")) {
                        continue;
                    }
                    missing.add(ref);
                    referrers.computeIfAbsent(ref, k -> new TreeSet<>()).add(self[0]);
                    if (ce.contains(ref + ".class")) {
                        missingInCe.add(ref);
                    }
                }
            }
        }

        System.out.println("missing com/hbm refs: " + missing.size());
        for (String m : missing) {
            System.out.println((missingInCe.contains(m) ? "  [in CE] " : "  [NOT IN CE] ") + m);
            Set<String> refs2 = referrers.get(m);
            if(refs2 != null) for(String rc : refs2) System.out.println("      <- " + rc);
        }
    }

    private static void collectFromDescriptor(String descriptor, Set<String> refs) {
        if (descriptor == null) {
            return;
        }
        Matcher matcher = CLASS_IN_DESC.matcher(descriptor);
        while (matcher.find()) {
            refs.add(matcher.group(1));
        }
    }

    private static Set<String> entryNames(ZipFile zip) {
        Set<String> names = new HashSet<>();
        try {
            for (Enumeration<? extends ZipEntry> en = zip.entries(); en.hasMoreElements(); ) {
                names.add(en.nextElement().getName());
            }
        } finally {
            try {
                zip.close();
            } catch (Exception ignored) {
            }
        }
        return names;
    }

    private static byte[] readFully(InputStream in) throws java.io.IOException {
        try (InputStream stream = in; java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream()) {
            byte[] chunk = new byte[8192];
            int read;
            while ((read = stream.read(chunk)) > 0) {
                bos.write(chunk, 0, read);
            }
            return bos.toByteArray();
        }
    }
}
