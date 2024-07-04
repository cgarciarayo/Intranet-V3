import { AXIOS } from '@/plugins/axios'

export const homeService = {
    getFutureComunicaPosts,
    getFutureBitesPosts,
}

function getFutureComunicaPosts (pageable, category) {
    return AXIOS({
        method: 'get',
        url: '/api/feedreader/getInternalBlogPosts2',
        params: {
            page:pageable.page,
            size:pageable.itemsPerPage,
            sort:pageable.sorting,
            category: category
        },
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}

function getFutureBitesPosts () {
    return AXIOS({
        method: 'get',
        url: '/api/feedreader/getPublicBlogPosts',
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
            Authorization: sessionStorage.getItem('token')
        }
    })
}
