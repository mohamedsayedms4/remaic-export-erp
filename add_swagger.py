import os
import re

DIR = "/home/mo/spring/export111/src/main/java/com/erp/controller"

for filename in os.listdir(DIR):
    if not filename.endswith(".java"): continue
    
    filepath = os.path.join(DIR, filename)
    with open(filepath, "r", encoding="utf-8") as f:
        content = f.read()
        
    original = content
        
    lines = content.split('\n')
    new_lines = []
    
    needs_operation = False
    needs_tag = "@Tag(" not in content
    
    for i, line in enumerate(lines):
        # Insert @Operation before mapping if missing
        m = re.match(r'^(\s*)@(Get|Post|Put|Patch|Delete)Mapping(\(.*\))?', line)
        if m:
            # Check previous 3 lines
            has_op = False
            for j in range(max(0, len(new_lines)-3), len(new_lines)):
                if "@Operation" in new_lines[j]:
                    has_op = True
                    break
            
            if not has_op:
                indent = m.group(1)
                mapping_type = m.group(2)
                mapping_path = m.group(3) or ""
                desc = f"{mapping_type} endpoint {mapping_path.replace('\"', '')}"
                new_lines.append(f'{indent}@Operation(summary = "{desc}")')
                needs_operation = True
        
        if needs_tag and line.startswith("public class"):
            class_name = filename[:-5].replace("Controller", "")
            new_lines.append(f'@Tag(name = "{class_name}", description = "API endpoints for {class_name}")')
            needs_tag = False
            
        new_lines.append(line)

    content = '\n'.join(new_lines)
    
    has_operation_import = "import io.swagger.v3.oas.annotations.Operation;" in content
    has_tag_import = "import io.swagger.v3.oas.annotations.tags.Tag;" in content
    
    if (needs_operation and not has_operation_import) or (("@Tag(" in content) and not has_tag_import):
        lines = content.split('\n')
        final_lines = []
        for line in lines:
            final_lines.append(line)
            if line.startswith("package"):
                if needs_operation and not has_operation_import:
                    final_lines.append("import io.swagger.v3.oas.annotations.Operation;")
                    has_operation_import = True
                if ("@Tag(" in content) and not has_tag_import:
                    final_lines.append("import io.swagger.v3.oas.annotations.tags.Tag;")
                    has_tag_import = True
        content = '\n'.join(final_lines)
    
    if content != original:
        with open(filepath, "w", encoding="utf-8") as f:
            f.write(content)
        print(f"Updated {filename}")
