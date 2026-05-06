const fs = require('fs');
const path = require('path');

function walk(dir) {
    const files = fs.readdirSync(dir);
    files.forEach(file => {
        const filePath = path.join(dir, file);
        if (fs.statSync(filePath).isDirectory()) {
            walk(filePath);
        } else if (file.endsWith('.vue')) {
            let content = fs.readFileSync(filePath, 'utf8');
            if (content.includes('/deep/')) {
                console.log(`Fixing ${filePath}`);
                content = content.replace(/\/deep\//g, '::v-deep ');
                fs.writeFileSync(filePath, content, 'utf8');
            }
        }
    });
}

walk('./src/views');
