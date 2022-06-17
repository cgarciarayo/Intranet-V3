import { AXIOS } from '@/plugins/axios'

export const homeService = {
    getFutureComunicaPosts,
    getFutureBitesPosts,
}

/* Executes the request to get last announcement of
 RRHH and Systems Department from Future Comunica */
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

/* Executes the request to get the last two publications
 of the Future Bites Blog */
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
