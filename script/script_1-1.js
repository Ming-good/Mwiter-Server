import http from 'k6/http';
import { sleep, check } from 'k6';
import {randomIntBetween} from 'https://jslib.k6.io/k6-utils/1.1.0/index.js'

export const options = {
  vus: 700,
  duration: '10s',
};

export default function() {
  const userId = randomIntBetween(1, 10000);
  const postId = randomIntBetween(1, 100);

  const url ="http://localhost:8080/likes";
  const payload = JSON.stringify({
    userId: userId,
    postId: postId
  });

  const params = {
    headers: {
      'Content-Type': 'application/json',
    },
  };

  const res = http.post(url,payload, params)

  check(res,{
    'status is 200': (r) => r.status ===200,
  })
}


