package com.goosker.levelzoverhaul;
import java.util.zip.ZipFile;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import org.objectweb.asm.tree.analysis.*;

public class UtilityMagicPatchTest {
 static int checks;
 public static void main(String[] args) throws Exception {
    try(var z=new ZipFile(args[0])){
        verify(z,"com/goosker/modpackutility/compat/StaffSpellCompat",2);
        verify(z,"com/goosker/modpackutility/compat/FireballStaff",1);
        verify(z,"com/goosker/modpackutility/mixin/SonorousStaffSpellMixin",1);
        verify(z,"com/goosker/modpackutility/mixin/SonorousStaffDamageTooltipMixin",1);
    }
    try(var z=new ZipFile(args[1])){verify(z,"com/kyanite/deeperdarker/content/items/SonorousStaffItem",0);}
    System.out.println(checks+" Utility/deeperdarker bytecode checks passed");
 }
 static void verify(ZipFile z,String name,int expected)throws Exception{
    var node=new ClassNode();new ClassReader(z.getInputStream(z.getEntry(name+".class"))).accept(node,0);
    int old=count(node,"com/goosker/modpackutility/compat/MagicDamage","bonus");
    if(old!=expected)throw new AssertionError(name+" expected "+expected+" old calls got "+old);
    XpBalanceMixinPlugin.patchMagic(name.replace('/','.'),node);
    if(count(node,"com/goosker/modpackutility/compat/MagicDamage","bonus")!=0)throw new AssertionError("flat bonus remains");
    if(count(node,"com/goosker/levelzoverhaul/DamageScaling","magic")<Math.max(1,expected))throw new AssertionError("missing scale");
    for(MethodNode m:node.methods){
        if((m.access&(Opcodes.ACC_ABSTRACT|Opcodes.ACC_NATIVE))==0)new Analyzer<BasicValue>(new BasicVerifier()).analyze(node.name,m);
    }
    System.out.println("PASS "+name);checks++;
 }
 static int count(ClassNode node,String owner,String method){
    int n=0;for(MethodNode m:node.methods)for(AbstractInsnNode i:m.instructions.toArray())
       if(i instanceof MethodInsnNode c&&c.owner.equals(owner)&&c.name.equals(method))n++;
    return n;
 }
}
