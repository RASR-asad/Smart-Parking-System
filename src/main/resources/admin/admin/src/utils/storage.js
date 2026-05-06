const storage = {
    set(key, value) {
        localStorage.setItem(key, JSON.stringify(value));
    },
    get(key) {
        const value = localStorage.getItem(key);
        if (!value) return "";
        try {
            // 尝试解析JSON，如果是字符串，返回解析后的值
            const parsed = JSON.parse(value);
            return typeof parsed === 'string' ? parsed : value;
        } catch (e) {
            // 如果不是JSON格式，直接返回原值
            return value;
        }
    },
    getObj(key) {
        return localStorage.getItem(key)?JSON.parse(localStorage.getItem(key)):null;
    },
    remove(key) {
        localStorage.removeItem(key);
    },
    clear() {
	localStorage.clear();
    }
}
export default storage;
