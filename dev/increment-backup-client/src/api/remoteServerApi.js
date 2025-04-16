import request from '../utils/axiosRequest.js'

const apiName = '/remoteServer'

export default {

    /**
     * 条件分页查询
     * @param data
     * @returns {*}
     */
    list(data) {
        return request({
            url: `${apiName}/list`,
            method: "post",
            data: data
        })
    },

    /**
     * 根据ID数组批量删除
     * @param ids
     * @returns {*}
     */
    removeById(id) {
        return request({
            url: `${apiName}/removeById`,
            method: "delete",
            params: { id: id }
        })
    },


    /**
     * 增加数据
     * @param data
     * @returns {*}
     */
    save(data) {
        console.log("保存数据源：" + JSON.stringify(data));
        return request({
            url: `${apiName}/save`,
            method: "post",
            data: data
        })
    },

    /**
     * 修改数据
     * @param data
     * @returns {*}
     */
    update(data) {
        return request({
            url: `${apiName}/update`,
            method: "post",
            data: data
        })
    },

    /**
     * 测试连接
     * @param data
     * @returns {*}
     */
    testConnection(data) {
        return request({
            url: `${apiName}/testConnection`,
            method: "post",
            data: data
        })
    }
}