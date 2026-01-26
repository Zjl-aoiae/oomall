docker node update --label-add mysql=yes node6
docker node update --label-add mongo1=yes course-node3
docker node update --label-add mongo2=yes course-node4
docker node update --label-add mongo3=yes course-node5


docker stack deploy -c system-service.yml --with-registry-auth system